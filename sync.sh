#!/bin/bash

# Navigate to project directory
cd "$(dirname "$0")"

# Check if a remote is set up
if ! git remote | grep -q "origin"; then
    echo "❌ Error: No remote 'origin' found. Please run: git remote add origin <your-github-url>"
    exit 1
fi

# Add all changes
git add .

# Commit with a timestamped message
msg="Automated update: $(date +'%Y-%m-%d %H:%M:%S')"
git commit -m "$msg"

# Push to the main branch
git push origin main

echo "✅ Successfully committed and pushed to GitHub!"
