# Build and optionally push the backend Docker image.
param(
    [string]$Image = "yourname/reservation-backend:latest",
    [string]$Context = ".",
    [switch]$Push
)

Write-Host "Building image $Image from context $Context..."
docker build -t $Image $Context

if ($LASTEXITCODE -ne 0) {
    Write-Error "Docker build failed."
    exit 1
}

if ($Push) {
    Write-Host "Pushing image $Image..."
    docker push $Image
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Docker push failed."
        exit 1
    }
}
