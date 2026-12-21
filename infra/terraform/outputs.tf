# ==============================================================================
# SWITCH UNIVERSAL GROUP — TERRAFORM OUTPUTS
# © 2026 Switch Universal Connect Integrated (Pty) Ltd
# ==============================================================================

output "alb_dns_name" {
  description = "Application Load Balancer Public DNS Endpoint"
  value       = aws_lb.api.dns_name
}

output "rds_endpoint" {
  description = "PostgreSQL 17 RDS Endpoint"
  value       = aws_db_instance.postgres.endpoint
}

output "redis_endpoint" {
  description = "ElastiCache Redis 7 Primary Endpoint"
  value       = aws_elasticache_cluster.redis.cache_nodes[0].address
}

output "secrets_manager_arn" {
  description = "AWS Secrets Manager Secret ARN for Server Credentials"
  value       = aws_secretsmanager_secret.api_secrets.arn
}
