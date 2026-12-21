# ==============================================================================
# SWITCH UNIVERSAL GROUP — TERRAFORM INFRASTRUCTURE AS CODE
# Primary Deployment Region: AWS af-south-1 (Cape Town, South Africa)
# Company: Switch Universal Connect Integrated (Pty) Ltd
# Copyright: © 2026 Switch Universal Connect Integrated (Pty) Ltd
# ==============================================================================

terraform {
  required_version = ">= 1.5.0"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.40.0"
    }
  }

  backend "s3" {
    bucket         = "switch-universal-tfstate-af-south-1"
    key            = "core/v1.1.0/terraform.tfstate"
    region         = "af-south-1"
    encrypt        = true
    dynamodb_table = "switch-universal-tflocks"
  }
}

provider "aws" {
  region = var.aws_region

  default_tags {
    tags = {
      Project     = "Switch Universal Group"
      Company     = "Switch Universal Connect Integrated (Pty) Ltd"
      Environment = var.environment
      ManagedBy   = "Terraform"
      Version     = "1.1.0"
    }
  }
}
