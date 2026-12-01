$ErrorActionPreference = "Stop"

Write-Host "=== 1. Starting Minikube ===" -ForegroundColor Cyan
minikube status 2>$null | Out-Null
if ($LASTEXITCODE -ne 0) {
    minikube start --driver=docker --cpus=2 --memory=3072
}
kubectl config use-context minikube

Write-Host "=== 2. Building local Docker images ===" -ForegroundColor Cyan
docker build -t akinator-backend:latest ./backend
docker build -t akinator-frontend:latest ./frontend

Write-Host "=== 3. Loading images into Minikube ===" -ForegroundColor Cyan
minikube image load akinator-backend:latest
minikube image load akinator-frontend:latest

Write-Host "=== 4. Deploying Kubernetes manifests ===" -ForegroundColor Cyan
$RenderedDir = Join-Path $env:TEMP "oraculum-k8s-minikube"
New-Item -ItemType Directory -Force -Path $RenderedDir | Out-Null
Get-ChildItem "./k8s/*.yaml" | ForEach-Object {
    $content = (Get-Content $_.FullName -Raw) `
        -replace "<ECR_REGISTRY>/oraculum-backend:latest", "akinator-backend:latest" `
        -replace "<ECR_REGISTRY>/oraculum-frontend:latest", "akinator-frontend:latest" `
        -replace "imagePullPolicy: Always", "imagePullPolicy: IfNotPresent" `
        -replace "type: LoadBalancer", "type: NodePort"
    Set-Content -Path (Join-Path $RenderedDir $_.Name) -Value $content
}
kubectl apply -f $RenderedDir

Write-Host "=== 5. Waiting for pods to become Ready ===" -ForegroundColor Cyan
kubectl rollout status deployment/mysql -n oraculum --timeout=300s
kubectl rollout status deployment/backend -n oraculum --timeout=300s
kubectl rollout status deployment/frontend -n oraculum --timeout=300s

kubectl get pods,svc -n oraculum
Write-Host ""
Write-Host "Open the app using:" -ForegroundColor Green
Write-Host "  minikube service frontend -n oraculum" -ForegroundColor Yellow
