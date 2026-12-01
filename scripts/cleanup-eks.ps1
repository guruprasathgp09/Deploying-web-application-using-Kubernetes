param(
    [string]$Region = "ap-south-1",
    [string]$ClusterName = "oraculum-eks-cluster"
)

$ErrorActionPreference = "Continue"

Write-Host "=== 1. Deleting Kubernetes namespace (removes LoadBalancer) ===" -ForegroundColor Cyan
kubectl delete namespace oraculum --ignore-not-found=true

Write-Host "=== 2. Deleting EKS cluster ($ClusterName) ===" -ForegroundColor Cyan
eksctl delete cluster --name $ClusterName --region $Region --wait

Write-Host "Cleanup complete." -ForegroundColor Green
