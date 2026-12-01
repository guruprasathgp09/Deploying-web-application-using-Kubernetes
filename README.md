# Oraculum (Akinator) — AWS EKS, Docker & Kubernetes DevOps Project

**Oraculum** (*"The Astral Mind-Reader"*) is a full-stack AI guessing game built with **React (Nginx)**, **Spring Boot (Java 21)**, and **MySQL 8.0**, containerized with **Docker** and deployed on **Kubernetes** (verified on **Minikube**, with ready-to-run **AWS EKS** & **ECR** manifests).

- **GitHub Repository:** `https://github.com/guruprasathgp09/end-to-end-deployment`

### Quick Clone

```powershell
git clone https://github.com/guruprasathgp09/end-to-end-deployment.git
cd end-to-end-deployment
```

---

## Architecture Overview

```text
Internet User
     │
     ▼
AWS LoadBalancer Service (frontend, port 80)
     │
     ▼
Frontend Pod (Nginx + React UI)
     │  ── /api/* proxied to http://backend:8080/api/
     ▼
Backend Service (ClusterIP, port 8080) ──► Backend Pod (Spring Boot 3.3 + Flyway)
                                                 │
                                                 ▼
                                           MySQL Service (ClusterIP, port 3306) ──► MySQL 8.0 Pod
```

### Project Structure

```text
.
├── backend/                  # Spring Boot API + Dockerfile
├── frontend/                 # React + Vite + Nginx + Dockerfile
├── k8s/                      # Simple Kubernetes YAML manifests
│   ├── 00-namespace.yaml     # Creates "oraculum" namespace
│   ├── 01-configmap.yaml     # Non-secret DB/CORS configuration
│   ├── 02-secret.yaml        # DB password, JWT secret, Admin password
│   ├── 03-mysql.yaml         # MySQL 8.0 Deployment & ClusterIP Service
│   ├── 04-backend.yaml       # Spring Boot Deployment & ClusterIP Service
│   └── 05-frontend.yaml      # Nginx/React Deployment & AWS LoadBalancer Service
├── scripts/
│   ├── deploy-eks.ps1        # One-command build, push to ECR & EKS deploy
│   ├── cleanup-eks.ps1       # Tears down K8s + EKS cluster to stop AWS billing
│   ├── deploy-minikube.ps1   # One-command local Kubernetes (Minikube) deploy
│   └── cleanup-minikube.ps1  # Tears down local Minikube deployment & cluster
├── .github/workflows/
│   └── docker-build.yml      # GitHub Actions CI check for Docker builds
├── docker-compose.yml        # Local 3-container Docker setup
└── eks-cluster.yaml          # Basic eksctl cluster definition (2 x t3.medium)
```

---

## Prerequisites

Install and configure these CLI tools before deploying:

1. **Docker Desktop** (running)
2. **AWS CLI v2** (`aws configure` — never commit your Access Key or Secret Key to GitHub!)
3. **eksctl**
4. **kubectl**

Verify they are installed:

```powershell
docker --version
aws --version
eksctl version
kubectl version --client
```

---

## Part 1: Run Locally with Docker Compose (and Take Docker Screenshot)

1. Open **Docker Desktop** and wait until the engine shows **Running**.
2. From the project root folder, start all 3 containers:

```powershell
docker compose up --build -d
```

3. Verify all 3 containers are running (`oraculum-mysql`, `oraculum-backend`, `oraculum-frontend`):

```powershell
docker ps
```

4. Open the app locally:
   - **Frontend UI:** `http://localhost:3000`
   - **Swagger API Docs:** `http://localhost:8080/swagger-ui.html`
5. **Screenshot Tip:** Open **Docker Desktop → Containers** (or **Images**) to capture a screenshot showing the running `oraculum-frontend`, `oraculum-backend`, and `oraculum-mysql` containers.

---

## Part 2: Push Docker Images to AWS ECR

Set your AWS account ID and region (example: `ap-south-1`):

```powershell
$AWS_REGION = "ap-south-1"
$AWS_ACCOUNT_ID = aws sts get-caller-identity --query Account --output text
$ECR_REGISTRY = "$AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com"
```

1. Create ECR repositories for backend and frontend:

```powershell
aws ecr create-repository --repository-name oraculum-backend --region $AWS_REGION
aws ecr create-repository --repository-name oraculum-frontend --region $AWS_REGION
```

2. Authenticate Docker with ECR:

```powershell
aws ecr get-login-password --region $AWS_REGION | docker login --username AWS --password-stdin $ECR_REGISTRY
```

3. Build and push both images:

```powershell
docker build -t "$ECR_REGISTRY/oraculum-backend:latest" ./backend
docker push "$ECR_REGISTRY/oraculum-backend:latest"

docker build -t "$ECR_REGISTRY/oraculum-frontend:latest" ./frontend
docker push "$ECR_REGISTRY/oraculum-frontend:latest"
```

> **Optional (Docker Hub instead of ECR):** Replace `$ECR_REGISTRY` with your Docker Hub username (after running `docker login`), push `<username>/oraculum-backend:latest` and `<username>/oraculum-frontend:latest`, and use that username in `k8s/04-backend.yaml` and `k8s/05-frontend.yaml`.

---

## Part 3: Create AWS EKS Cluster & Deploy to Kubernetes

### Option A: Automated PowerShell Script (Easiest)

```powershell
.\scripts\deploy-eks.ps1
```

### Option B: Step-by-Step Manual Commands

1. **Create the EKS cluster** (takes ~15–20 minutes):

```powershell
eksctl create cluster -f eks-cluster.yaml
```

2. **Verify cluster nodes:**

```powershell
kubectl get nodes
```

3. **Update `<ECR_REGISTRY>` in Kubernetes manifests** (`k8s/04-backend.yaml` and `k8s/05-frontend.yaml`), then apply all manifests:

```powershell
kubectl apply -f k8s/
```

4. **Check pods and get the public LoadBalancer URL:**

```powershell
kubectl get pods -n oraculum
kubectl get svc -n oraculum
```

Wait 1–2 minutes for `frontend` `EXTERNAL-IP` (an `*.elb.amazonaws.com` hostname) and open `http://<EXTERNAL-IP>` in your browser.

---

## Part 4: Cleanup (Avoid AWS Charges)

When you finish testing and taking screenshots, delete the Kubernetes namespace (which deletes the AWS LoadBalancer) and delete the EKS cluster:

```powershell
.\scripts\cleanup-eks.ps1
```

Or manually:

```powershell
kubectl delete namespace oraculum
eksctl delete cluster -f eks-cluster.yaml
```

---

## Alternative: Run on Local Kubernetes (Minikube)

If you want to run and test the Kubernetes manifests locally without an AWS account:

```powershell
.\scripts\deploy-minikube.ps1
```

To tear down the Minikube cluster afterward:

```powershell
.\scripts\cleanup-minikube.ps1
```

---

## Deployment Screenshots

### 1. Docker Containers & Images (`docker ps` / `docker images`)
![Docker Containers and Images](docs/screenshots/docker-containers.png)

### 2. Kubernetes Dashboard (`oraculum` Namespace)
![Kubernetes Dashboard](docs/screenshots/k8s-dashboard.png)

### 3. Kubernetes Cluster & Resources (`kubectl get all -n oraculum`)
![kubectl Output](docs/screenshots/kubectl-pods-svc.png)

### 4. Live Oraculum Web Application
![Oraculum Live UI](docs/screenshots/app-live.png)

### 5. AWS ECR & EKS Screenshots *(Pending Unrestricted AWS Account)*
The AWS EKS configuration ([eks-cluster.yaml](eks-cluster.yaml)), Kubernetes manifests ([k8s/](k8s/)), and automated scripts ([scripts/deploy-eks.ps1](scripts/deploy-eks.ps1), [scripts/cleanup-eks.ps1](scripts/cleanup-eks.ps1)) are ready in this repository. Once deployed with an unrestricted AWS account, add:
- `docs/screenshots/aws-ecr-repos.png` — AWS ECR repositories (`oraculum-backend`, `oraculum-frontend`)
- `docs/screenshots/eks-cluster.png` — AWS EKS console showing `oraculum-eks-cluster` (`Active`)
