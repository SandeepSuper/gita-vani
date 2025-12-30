# Deploy Data Fix to AWS
# Usage: .\deploy_fix.ps1

$KEY_PATH = "C:\Users\pc\Downloads\FireShot\pem\gita-key.pem"
$SERVER_IP = "13.126.216.84"
$USER = "ec2-user"
$REMOTE_PATH = "/home/ec2-user/gita-app/backend/src/main/resources/data.sql"

# 1. Check if Key exists
if (-not (Test-Path $KEY_PATH)) {
    Write-Host "Error: Key file '$KEY_PATH' not found!" -ForegroundColor Red
    Write-Host "Please copy your .pem file here or edit the script."
    exit 1
}

# 2. Upload Backend Code (Dockerfile was missing)
Write-Host "Syncing backend code..." -ForegroundColor Cyan
scp -r -i $KEY_PATH -o StrictHostKeyChecking=no backend "${USER}@${SERVER_IP}:~/gita-app/"

if ($LASTEXITCODE -ne 0) {
    Write-Host "Upload Failed!" -ForegroundColor Red
    exit 1
}

# 3. Restart Backend to apply changes
Write-Host "Restarting Backend Service..." -ForegroundColor Cyan
# Using split build command to avoid buildx dependency issues
# Added cleanup commands to fix 'No space left on device'
$CMD = "cd gita-app && sudo docker system prune -f && sudo docker builder prune -af && sudo docker build -t ec2-user-backend ./backend && sudo docker-compose up -d --no-build backend"
ssh -i $KEY_PATH -o StrictHostKeyChecking=no "${USER}@${SERVER_IP}" $CMD

if ($LASTEXITCODE -eq 0) {
    Write-Host "Deployment Successful! ✨" -ForegroundColor Green
    Write-Host "New data will be live in ~30 seconds."
}
else {
    Write-Host "Restart Failed!" -ForegroundColor Red
}
