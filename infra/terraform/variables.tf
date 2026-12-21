# ==============================================================================
# SWITCH UNIVERSAL GROUP — TERRAFORM VARIABLES
# © 2026 Switch Universal Connect Integrated (Pty) Ltd
# ==============================================================================

variable "aws_region" {
  type        = string
  default     = "af-south-1"
  description = "AWS preferred deployment region (Cape Town)"
}

variable "environment" {
  type        = string
  default     = "production"
  description = "Deployment environment (development, staging, production)"
}

variable "vpc_cidr" {
  type        = string
  default     = "10.20.0.0/16"
  description = "VPC CIDR block"
}

variable "domain_name" {
  type        = string
  default     = "switchuniversal.com"
  description = "Root domain name for SSL certificates and ALB routing"
}

variable "db_instance_class" {
  type        = string
  default     = "db.t4g.medium"
  description = "PostgreSQL 17 RDS instance class"
}

variable "redis_node_type" {
  type        = string
  default     = "cache.t4g.small"
  description = "ElastiCache Redis 7 node type"
}

variable "ecs_task_cpu" {
  type        = number
  default     = 1024
  description = "Fargate Task CPU units (1 vCPU)"
}

variable "ecs_task_memory" {
  type        = number
  default     = 2048
  description = "Fargate Task Memory in MB (2 GB)"
}
