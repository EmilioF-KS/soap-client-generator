# Build the Docker image
docker build -t soap-client-generator:latest .

# Test locally using docker-compose
docker-compose up

# Deploy AKS:
# 1. Create an azure Container Registry (ACR)
az acr create --resource-group your-resource-group --name your-acr --sku Basic

# 2. Authentication ACR
az acr login --name your-acr

# 3. Tag images
docker tag soap-client-generator:latest your-acr.azurecr.io/soap-client-generator:latest

# 4. push imagen in acr
docker push your-acr.azurecr.io/soap-client-generator:latest

# 5. Create a AKS cluster (if doesn't exist)
az aks create --resource-group your-resource-group --name your-aks-cluster --node-count 1 --generate-ssh-keys

# 6. Get credentials kubectl
az aks get-credentials --resource-group your-resource-group --name your-aks-cluster

# 7. Deploy in AKS
kubectl apply -f k8s/deployment.yaml