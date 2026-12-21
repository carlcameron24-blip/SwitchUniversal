# ==============================================================================
# SWITCH UNIVERSAL GROUP — RDS POSTGRESQL 17 (af-south-1)
# © 2026 Switch Universal Connect Integrated (Pty) Ltd
# ==============================================================================

resource "aws_db_subnet_group" "rds" {
  name       = "switch-universal-rds-subnets-${var.environment}"
  subnet_ids = [aws_subnet.private_1.id, aws_subnet.private_2.id]

  tags = {
    Name = "switch-universal-rds-subnets"
  }
}

resource "aws_security_group" "rds" {
  name        = "switch-universal-rds-sg-${var.environment}"
  description = "Allow inbound PostgreSQL traffic from ECS application tasks"
  vpc_id      = aws_vpc.main.id

  ingress {
    from_port       = 5432
    to_port         = 5432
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

resource "aws_db_instance" "postgres" {
  identifier             = "switch-universal-db-${var.environment}"
  engine                 = "postgres"
  engine_version         = "17.2"
  instance_class         = var.db_instance_class
  allocated_storage      = 50
  max_allocated_storage  = 500
  storage_type           = "gp3"
  storage_encrypted      = true
  db_name                = "switch_universal_core"
  username               = "switch_admin"
  password               = "SwitchCorePostgres2026Secure!" # In production, fetched from AWS Secrets Manager
  db_subnet_group_name   = aws_db_subnet_group.rds.name
  vpc_security_group_ids = [aws_security_group.rds.id]
  skip_final_snapshot    = var.environment != "production"
  backup_retention_period = 30
  multi_az               = var.environment == "production"

  tags = {
    Name = "switch-universal-postgres-17"
  }
}
