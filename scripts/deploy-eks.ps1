param(
    [string]$Region = "ap-south-1",
    [string]$ClusterName = "oraculum-eks-cluster"
)

$ErrorActionPreference = "Stop"

Write-Host "=== 1. Checking AWS identity ===" -ForegroundColor Cyan
$AccountId = aws sts get-caller-identity --query Account --output text
if (-not $AccountId) { throw "AWS CLI is not configured. Run 'aws configure' first." }
$EcrRegistry = "$AccountId.dkr.ecr.$Region.amazonaws.com"
Write-Host "Using AWS Account: $AccountId | Region: $Region" -ForegroundColor Green

Write-Host "=== 2. Creating ECR repositories (if missing) ===" -ForegroundColor Cyan
foreach ($repo in @("oraculum-backend", "oraculum-frontend")) {
    aws ecr describe-repositories --repository-names $repo --region $Region 2>$null | Out-Null
    if ($LASTEXITCODE -ne 0) {
        aws ecr create-repository --repository-name $repo --region $Region | Out-Null
        Write-Host "Created ECR repo: $repo"
    } else {
        Write-Host "ECR repo already exists: $repo"
    }
}

Write-Host "=== 3. Logging Docker into AWS ECR ===" -ForegroundColor Cyan
aws ecr get-login-password --region $Region | docker login --username AWS --password-stdin $EcrRegistry

Write-Host "=== 4. Building & pushing Docker images ===" -ForegroundColor Cyan
docker build -t "$EcrRegistry/oraculum-backend:latest" ./backend
docker push "$EcrRegistry/oraculum-backend:latest"

docker build -t "$EcrRegistry/oraculum-frontend:latest" ./frontend
docker push "$EcrRegistry/oraculum-frontend:latest"

Write-Host "=== 5. Checking / creating EKS cluster ===" -ForegroundColor Cyan
eksctl get cluster --name $ClusterName --region $Region 2>$null | Out-Null
if ($LASTEXITCODE -ne 0) {
    Write-Host "Creating EKS cluster ($ClusterName)... this takes ~15-20 minutes." -ForegroundColor Yellow
    eksctl create cluster -f eks-cluster.yaml
} else {
    Write-Host "EKS cluster already exists: $ClusterName"
    aws eks update-kubeconfig --name $ClusterName --region $Region
}

Write-Host "=== 6. Deploying Kubernetes manifests ===" -ForegroundColor Cyan
$RenderedDir = Join-Path $env:TEMP "oraculum-k8s-rendered"
New-Item -ItemType Directory -Force -Path $RenderedDir | Out-Null
Get-ChildItem "./k8s/*.yaml" | ForEach-Object {
    $content = (Get-Content $_.FullName -Raw).Replace("<ECR_REGISTRY>", $EcrRegistry)
    Set-Content -Path (Join-Path $RenderedDir $_.Name) -Value $content
}
kubectl apply -f $RenderedDir

Write-Host "=== 7. Waiting for pods & LoadBalancer URL ===" -ForegroundColor Cyan
kubectl rollout status deployment/mysql -n oraculum --timeout=300s
kubectl rollout status deployment/backend -n oraculum --timeout=300s
kubectl rollout status deployment/frontend -n oraculum --timeout=300s

kubectl get pods,svc -n oraculum
$LbHost = kubectl get svc frontend -n oraculum -o jsonpath="{.status.loadBalancer.ingress[0].hostname}"
Write-Host ""
Write-Host "Deployment complete! Open in browser once DNS propagates:" -ForegroundColor Green
Write-Host "  http://$LbHost" -ForegroundColor Yellow
