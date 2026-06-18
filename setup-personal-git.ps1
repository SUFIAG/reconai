# Setup Git for Personal GitHub Account (Isolated from Company Account)
# This script configures this repository to use your personal GitHub account
# without affecting your company account configuration

Write-Host "=== Setting Up Personal GitHub Account for This Repository ===" -ForegroundColor Cyan
Write-Host ""

# Get personal GitHub details
Write-Host "Please provide your PERSONAL GitHub details:" -ForegroundColor Yellow
$personalEmail = Read-Host "Enter your personal email address"
$personalUsername = Read-Host "Enter your personal GitHub username"
$repoName = Read-Host "Enter the repository name you want to create (e.g., reconiq)"

Write-Host ""
Write-Host "Choose authentication method:" -ForegroundColor Yellow
Write-Host "1. HTTPS (easier, uses GitHub Personal Access Token)"
Write-Host "2. SSH (more secure, requires SSH key setup)"
$authChoice = Read-Host "Enter your choice (1 or 2)"

# Navigate to project directory
$projectDir = "C:\Users\sufyan.abdulghani\Downloads\MVP\reconiq"
Set-Location $projectDir

# Initialize Git repository if not already initialized
if (-not (Test-Path ".git")) {
    Write-Host "Initializing Git repository..." -ForegroundColor Green
    git init
} else {
    Write-Host "Git repository already initialized." -ForegroundColor Green
}

# Configure local Git settings (overrides global config for this repo only)
Write-Host "Configuring local Git settings for personal account..." -ForegroundColor Green
git config --local user.name "$personalUsername"
git config --local user.email "$personalEmail"

Write-Host ""
Write-Host "Local Git configuration set:" -ForegroundColor Green
Write-Host "  Name: $personalUsername"
Write-Host "  Email: $personalEmail"
Write-Host ""

# Setup .gitignore if it doesn't exist
if (-not (Test-Path ".gitignore")) {
    Write-Host "Creating .gitignore..." -ForegroundColor Green
    @"
# Node modules
node_modules/
reconiq-frontend/node_modules/

# Build outputs
reconiq-frontend/.next/
reconiq-frontend/out/
reconiq-backend/target/

# Environment files
.env
.env.local
.env.production
*.env

# IDE
.idea/
.vscode/
*.iml

# OS files
.DS_Store
Thumbs.db

# Logs
*.log
logs/
reconiq-backend/logs/

# Database
*.db
reconiq-backend/data/

# Temporary files
*.tmp
*.temp
"@ | Out-File -FilePath ".gitignore" -Encoding UTF8
}

if ($authChoice -eq "1") {
    # HTTPS Setup
    Write-Host "=== HTTPS Setup ===" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "You'll need a GitHub Personal Access Token (PAT)." -ForegroundColor Yellow
    Write-Host ""
    Write-Host "To create one:" -ForegroundColor Yellow
    Write-Host "1. Go to https://github.com/settings/tokens" -ForegroundColor White
    Write-Host "2. Click 'Generate new token' -> 'Generate new token (classic)'" -ForegroundColor White
    Write-Host "3. Give it a name (e.g., 'Reconiq Project')" -ForegroundColor White
    Write-Host "4. Select scopes: 'repo' (full control)" -ForegroundColor White
    Write-Host "5. Click 'Generate token' and COPY the token" -ForegroundColor White
    Write-Host ""

    $token = Read-Host "Enter your Personal Access Token (PAT)" -AsSecureString
    $tokenPlain = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($token))

    # Set remote URL with token embedded
    $remoteUrl = "https://${tokenPlain}@github.com/${personalUsername}/${repoName}.git"

    # Check if remote exists
    $remoteExists = git remote get-url origin 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Updating existing remote 'origin'..." -ForegroundColor Green
        git remote set-url origin $remoteUrl
    } else {
        Write-Host "Adding remote 'origin'..." -ForegroundColor Green
        git remote add origin $remoteUrl
    }

    Write-Host ""
    Write-Host "=== Next Steps ===" -ForegroundColor Cyan
    Write-Host "1. Create the repository on GitHub:" -ForegroundColor Yellow
    Write-Host "   - Go to https://github.com/new" -ForegroundColor White
    Write-Host "   - Repository name: $repoName" -ForegroundColor White
    Write-Host "   - Make it Private or Public (your choice)" -ForegroundColor White
    Write-Host "   - DO NOT initialize with README" -ForegroundColor White
    Write-Host ""
    Write-Host "2. Then run: .\push-to-personal-github.ps1" -ForegroundColor Yellow

} elseif ($authChoice -eq "2") {
    # SSH Setup
    Write-Host "=== SSH Setup ===" -ForegroundColor Cyan
    Write-Host ""

    $sshDir = "$env:USERPROFILE\.ssh"
    $personalKeyPath = "$sshDir\id_rsa_personal_github"

    # Check if SSH key already exists
    if (Test-Path $personalKeyPath) {
        Write-Host "Personal SSH key already exists at: $personalKeyPath" -ForegroundColor Green
    } else {
        Write-Host "Generating SSH key for personal GitHub account..." -ForegroundColor Green
        ssh-keygen -t rsa -b 4096 -C "$personalEmail" -f $personalKeyPath -N '""'
    }

    # Setup SSH config
    $sshConfigPath = "$sshDir\config"
    $sshConfig = @"

# Personal GitHub Account
Host github-personal
    HostName github.com
    User git
    IdentityFile $personalKeyPath
    IdentitiesOnly yes

"@

    if (Test-Path $sshConfigPath) {
        $existingConfig = Get-Content $sshConfigPath -Raw
        if ($existingConfig -notmatch "Host github-personal") {
            Add-Content -Path $sshConfigPath -Value $sshConfig
            Write-Host "Added personal GitHub config to SSH config file." -ForegroundColor Green
        } else {
            Write-Host "SSH config for personal GitHub already exists." -ForegroundColor Green
        }
    } else {
        $sshConfig | Out-File -FilePath $sshConfigPath -Encoding UTF8
        Write-Host "Created SSH config file with personal GitHub settings." -ForegroundColor Green
    }

    # Set remoteURL using SSH alias
    $remoteUrl = "git@github-personal:${personalUsername}/${repoName}.git"

    # Check if remote exists
    $remoteExists = git remote get-url origin 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Updating existing remote 'origin'..." -ForegroundColor Green
        git remote set-url origin $remoteUrl
    } else {
        Write-Host "Adding remote 'origin'..." -ForegroundColor Green
        git remote add origin $remoteUrl
    }

    Write-Host ""
    Write-Host "=== Next Steps ===" -ForegroundColor Cyan
    Write-Host "1. Add SSH key to your personal GitHub account:" -ForegroundColor Yellow
    Write-Host "   - Copy the public key:" -ForegroundColor White
    Write-Host ""

    if (Test-Path "$personalKeyPath.pub") {
        $publicKey = Get-Content "$personalKeyPath.pub"
        Write-Host "   $publicKey" -ForegroundColor White
        Write-Host ""
        Write-Host "   (Key copied above - select and copy it)" -ForegroundColor Gray
    }

    Write-Host ""
    Write-Host "   - Go to https://github.com/settings/keys" -ForegroundColor White
    Write-Host "   - Click 'New SSH key'" -ForegroundColor White
    Write-Host "   - Title: 'Personal PC - Reconiq'" -ForegroundColor White
    Write-Host "   - Paste the key above" -ForegroundColor White
    Write-Host ""
    Write-Host "2. Create the repository on GitHub:" -ForegroundColor Yellow
    Write-Host "   - Go to https://github.com/new" -ForegroundColor White
    Write-Host "   - Repository name: $repoName" -ForegroundColor White
    Write-Host "   - Make it Private or Public (your choice)" -ForegroundColor White
    Write-Host "   - DO NOT initialize with README" -ForegroundColor White
    Write-Host ""
    Write-Host "3. Test SSH connection:" -ForegroundColor Yellow
    Write-Host "   ssh -T git@github-personal" -ForegroundColor White
    Write-Host ""
    Write-Host "4. Then run: .\push-to-personal-github.ps1" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "=== Configuration Complete! ===" -ForegroundColor Green
Write-Host ""
Write-Host "Your global Git config (company account) remains unchanged:" -ForegroundColor Cyan
git config --global user.name
git config --global user.email
Write-Host ""
Write-Host "This repository will use (local config):" -ForegroundColor Cyan
git config --local user.name
git config --local user.email
Write-Host ""
Write-Host "Everything is isolated! 🎉" -ForegroundColor Green

