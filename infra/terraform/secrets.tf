# ==============================================================================
# SWITCH UNIVERSAL GROUP — SECRETS MANAGER & S3 BACKUPS (af-south-1)
# © 2026 Switch Universal Connect Integrated (Pty) Ltd
# ==============================================================================

resource "aws_secretsmanager_secret" "api_secrets" {
  name                    = "switch-universal/core/${var.environment}/credentials"
  recovery_window_in_days = 30

  tags = {
    Description = "Server-side API keys and credentials for Switch Universal Group"
  }
}

resource "aws_s3_bucket" "backups" {
  bucket = "switch-universal-core-backups-af-south-1"

  tags = {
    Name = "switch-universal-backups"
  }
}

resource "aws_s3_bucket_versioning" "backups" {
  bucket = aws_s3_bucket.backups.id
  versioning_configuration {
    status = "Enabled"
  }
}

resource "aws_s3_bucket_server_side_encryption_configuration" "backups" {
  bucket = aws_s3_bucket.backups.id

  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm = "AES256"
    }
  }
}
