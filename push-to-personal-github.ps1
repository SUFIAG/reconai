# Push Changes to Personal GitHub Account
# This script stages, commits, and pushes your code to your personal GitHub

Write-Host "=== Pushing to Personal GitHub Account ===" -ForegroundColor Cyan
Write-Host ""

# Navigate to project directory
$projectDir = "C:\Users\sufyan.abdulghani\Downloads\MVP\reconiq"
Set-Location $projectDir

# Verify we're using local config
Write-Host "Repository Configuration:" -ForegroundColor Yellow
Write-Host "  Name: " -NoNewline
git config --local user.name
Write-Host "  Email: " -NoNewline
git config --local user.email
Write-Host ""

# Check Git status
Write-Host "Checking repository status..." -ForegroundColor Green
git status

Write-Host ""
$proceed = Read-Host "Do you want to proceed with adding all files? (Y/N)"

if ($proceed -eq "Y" -or $proceed -eq "y") {
    # Add all files
    Write-Host "Adding all files..." -ForegroundColor Green
    git add .

    # Show what will be committed
    Write-Host ""
    Write-Host "Files to be committed:" -ForegroundColor Yellow
    git status --short

    Write-Host ""
    $commitMessage = Read-Host "Enter commit message (or press Enter for default)"

    if ([string]::IsNullOrWhiteSpace($commitMessage)) {
        $commitMessage = "Initial commit: Reconiq project"
    }

    # Commit changes
    Write-Host "Committing changes..." -ForegroundColor Green
    git commit -m "$commitMessage"

    # Push to remote
    Write-Host ""
    Write-Host "Pushing to personal GitHub..." -ForegroundColor Green

    # Check if main or master branch
    $currentBranch = git branch --show-current
    if ([string]::IsNullOrWhiteSpace($currentBranch)) {
        # No branch exists yet, create main
        git branch -M main
        $currentBranch = "main"
    }

    Write-Host "Pushing branch: $currentBranch" -ForegroundColor Yellow
    git push -u origin $currentBranch

    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "=== SUCCESS! ===" -ForegroundColor Green
        Write-Host "Your code has been pushed to your personal GitHub account! 🎉" -ForegroundColor Green
        Write-Host ""

        # Get remote URL (sanitized for display)
        $remoteUrl = git remote get-url origin
        $displayUrl = $remoteUrl -replace "https://.*@github.com", "https://github.com"
        $displayUrl = $displayUrl -replace "git@github-personal:", "git@github.com:"
        Write-Host "Repository URL: $displayUrl" -ForegroundColor Cyan
    } else {
        Write-Host ""
        Write-Host "=== ERROR ===" -ForegroundColor Red
        Write-Host "Push failed. Please check the error messages above." -ForegroundColor Red
        Write-Host ""
        Write-Host "Common issues:" -ForegroundColor Yellow
        Write-Host "- Repository doesn't exist on GitHub (create it first)" -ForegroundColor White
        Write-Host "- SSH key not added to GitHub (for SSH method)" -ForegroundColor White
        Write-Host "- Invalid Personal Access Token (for HTTPS method)" -ForegroundColor White
        Write-Host "- Network/firewall issues" -ForegroundColor White
    }
} else {
    Write-Host "Operation cancelled." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Your company Git config remains unchanged globally!" -ForegroundColor Green

