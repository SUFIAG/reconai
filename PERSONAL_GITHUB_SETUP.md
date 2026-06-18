# Quick Guide: Push to Personal GitHub (Isolated from Company Account)

## Problem
You have 2 GitHub accounts (company & personal) and need to push this project to your personal account without affecting your company account configuration.

## Solution
This setup uses **local Git configuration** that overrides global settings for this repository only.

## Step-by-Step Instructions

### Step 1: Run Setup Script
```powershell
.\setup-personal-git.ps1
```

This script will:
- Initialize Git in this repository (if needed)
- Set LOCAL Git config (name & email) for this repo only
- Configure authentication (HTTPS or SSH)
- Create .gitignore file
- **NOT touch your global company Git settings**

You'll be asked to choose:
- **Option 1 (HTTPS)**: Easier, requires Personal Access Token
- **Option 2 (SSH)**: More secure, requires SSH key setup

### Step 2: Create Repository on GitHub
1. Go to your **personal GitHub account**
2. Visit: https://github.com/new
3. Create new repository (e.g., "reconiq")
4. **DO NOT** initialize with README
5. Choose Private or Public

### Step 3: Push Your Code
```powershell
.\push-to-personal-github.ps1
```

This will:
- Show you what will be committed
- Ask for commit message
- Push to your personal GitHub

## How It Works (Isolation Explained)

### Global Config (Unchanged - Company Account)
```bash
git config --global user.name    # Your company username
git config --global user.email   # sufyan.abdulghani@cloudsolutions.com.sa
```
This is used for ALL other Git repositories on your computer.

### Local Config (This Repository Only - Personal Account)
```bash
git config --local user.name     # Your personal username
git config --local user.email    # Your personal email
```
This ONLY affects the `reconiq` repository. Local config always overrides global config.

### Authentication Isolation

#### Option 1: HTTPS with Personal Access Token
- Uses token embedded in remote URL
- Token is stored locally in this repo only
- Doesn't affect company credentials

#### Option 2: SSH with Separate Key
```
~/.ssh/config contains:

# Company GitHub (default)
Host github.com
    HostName github.com
    User git
    IdentityFile ~/.ssh/id_rsa

# Personal GitHub (isolated)
Host github-personal
    HostName github.com
    User git
    IdentityFile ~/.ssh/id_rsa_personal_github
```
- Different SSH keys for different accounts
- This repo uses `github-personal` alias
- Other repos use default `github.com`

## Verification

Check your configuration:
```powershell
# Check global (company) - unchanged
git config --global user.email

# Check this repo (personal)
cd C:\Users\sufyan.abdulghani\Downloads\MVP\reconiq
git config --local user.email
```

## Future Usage

**When working on company projects:**
- Use regular Git commands
- Your global company config will be used

**When working on this personal project:**
- Navigate to this folder
- Local config automatically applies
- All commits use your personal account

## Troubleshooting

### Issue: "Repository not found"
**Solution**: Create the repository on GitHub first (Step 2)

### Issue: "Authentication failed" (HTTPS)
**Solution**: 
1. Create Personal Access Token: https://github.com/settings/tokens
2. Scopes needed: `repo` (full control)
3. Re-run setup script with new token

### Issue: "Permission denied" (SSH)
**Solution**:
1. Add SSH key to GitHub: https://github.com/settings/keys
2. Test connection: `ssh -T git@github-personal`

### Issue: "Wrong account being used"
**Solution**: Check local config
```powershell
git config --local user.email  # Should show personal email
git config --local user.name   # Should show personal username
```

## Additional Commands

### Check which account will be used for commits:
```powershell
git config user.email
```

### View all remote configurations:
```powershell
git remote -v
```

### Change commit author if you made a mistake:
```powershell
git commit --amend --author="Your Name <your.email@personal.com>"
```

## Benefits of This Approach

✅ **Complete Isolation**: Company and personal accounts never interfere  
✅ **No Global Changes**: Your company setup remains untouched  
✅ **Easy to Use**: Just navigate to folder and use normal Git commands  
✅ **Secure**: Credentials are kept separate  
✅ **Scalable**: Can have multiple personal projects this way  

## Files Created

1. `setup-personal-git.ps1` - Initial setup script
2. `push-to-personal-github.ps1` - Push changes script
3. `PERSONAL_GITHUB_SETUP.md` - This guide
4. `.gitignore` - Excludes sensitive/unnecessary files

---

**Note**: Your global Git configuration for company projects is completely safe and unchanged! 🎉

