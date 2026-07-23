#!/usr/bin/env bash
set -euo pipefail

echo "============================================================"
echo "SafeNest Supabase Edge Functions Deployment Script"
echo "============================================================"

# Verify Supabase CLI installation
if ! command -v supabase &> /dev/null; then
    echo "ERROR: 'supabase' CLI is not installed or not in PATH."
    exit 1
fi

FUNCTIONS=(
  "generate-livekit-token"
  "send-fcm"
  "drive-upload-token"
  "request-playback"
  "log-security-event"
)

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR/.."

echo "Deploying ${#FUNCTIONS[@]} Edge Functions..."
for fn in "${FUNCTIONS[@]}"; do
    echo "------------------------------------------------------------"
    echo "Deploying Edge Function: $fn"
    supabase functions deploy "$fn" --no-verify-jwt
    echo "Successfully deployed: $fn"
done

echo "------------------------------------------------------------"
echo "Edge Functions Deployment Complete."
