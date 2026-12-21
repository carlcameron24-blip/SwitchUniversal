# ==============================================================================
# SWITCH UNIVERSAL GROUP — ELASTICACHE REDIS 7 (af-south-1)
# © 2026 Switch Universal Connect Integrated (Pty) Ltd
# ==============================================================================

resource "aws_elasticache_subnet_group" "redis" {
  name       = "switch-universal-redis-subnets-${var.environment}"
  subnet_ids = [aws_subnet.private_1.id, aws_subnet.private_2.id]
}

resource "aws_security_group" "redis" {
  name        = "switch-universal-redis-sg-${var.environment}"
  description = "Allow inbound Redis traffic from ECS application tasks"
  vpc_id      = aws_vpc.main.id

  ingress {
    from_port       = 6379
    to_port         = 6379
    protocol        = "tcp"
    security_groups = [aws_security_group.ecs_tasks.id]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }
}

resource "aws_elasticache_cluster" "redis" {
  cluster_id           = "switch-universal-redis-${var.environment}"
  engine               = "redis"
  node_type            = var.redis_node_type
  num_cache_nodes      = 1
  parameter_group_name = "default.redis7"
  engine_version       = "7.0"
  port                 = 6379
  subnet_group_name    = aws_elasticache_subnet_group.redis.name
  security_group_ids   = [aws_security_group.redis.id]

  tags = {
    Name = "switch-universal-redis-7"
  }
}
