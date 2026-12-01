$ErrorActionPreference = "Continue"

Write-Host "=== 1. Deleting Kubernetes namespace ===" -ForegroundColor Cyan
kubectl delete namespace oraculum --ignore-not-found=true

Write-Host "=== 2. Deleting Minikube cluster ===" -ForegroundColor Cyan
minikube delete

Write-Host "Cleanup complete." -ForegroundColor Green
