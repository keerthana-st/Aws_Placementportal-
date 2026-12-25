# AWS Cloud Deployment Guide — Student Placement Portal

> **Cost Warning:** Do **not** assume AWS Free Tier covers every service or duration. Check the AWS Pricing Calculator for your region (e.g., `ap-south-1` Mumbai) and set an **AWS Billing Budget Alarm** before launching resources. Always terminate unused EC2/RDS/ALB resources after demos.

## Recommended Phased Architecture

```text
User Browser
   │
   ▼
Route 53 (DNS)  ──►  CloudFront (HTTPS + Static Assets)
                           │
                           ▼
              Application Load Balancer (ALB)
                           │
                           ▼
         EC2 Instance(s) — Spring Boot JAR (Java 21)
         (Private/Public Subnet, IAM Instance Role)
            │                    │                  │
            ▼                    ▼                  ▼
    RDS MySQL 8.0          Amazon S3          CloudWatch
   (Private Subnet)     (Resumes Bucket)     (Logs & Alarms)
```

---

## Step 1: IAM & Security Setup
1. Never use the root AWS account for deployments. Create an IAM admin user with MFA.
2. Create an **IAM Role** for EC2 (`PlacementPortalEC2Role`) with least-privilege policies:
   - `s3:PutObject`, `s3:GetObject`, `s3:DeleteObject` scoped **only** to `arn:aws:s3:::<your-resume-bucket>/resumes/*`
   - `CloudWatchAgentServerPolicy` (for logs/metrics)
3. **Never** hardcode AWS access keys, `DB_PASSWORD`, or `JWT_SECRET` inside code or GitHub.

## Step 2: VPC & Security Groups
- Create a VPC (or use default with locked-down Security Groups):
  - **ALB SG:** Allow `80`/`443` from `0.0.0.0/0`.
  - **EC2 SG:** Allow `8080` from ALB SG (or `80`/`443` directly if skipping ALB to save cost). Allow SSH `22` only from your IP.
  - **RDS SG:** Allow `3306` **only** from EC2 SG — **never** open `3306` to `0.0.0.0/0`.

## Step 3: Amazon RDS for MySQL 8.0
- Engine: MySQL 8.0, DB name: `aws_placementportal`, Single-AZ `db.t3.micro` (or smallest available class) for demos.
- Disable **Public Access** if EC2 is in the same VPC.
- Enable automated backups (1–7 days for demo).
- **Cost Note:** RDS bills hourly even when idle; stop/delete after demos to avoid charges.

## Step 4: Amazon S3 (Resume Storage)
- Create a **private** bucket (e.g., `placementportal-resumes-<unique-id>`).
- Keep **Block All Public Access** enabled.
- Enable default encryption (SSE-S3) and Versioning.
- To wire real S3 uploads into Spring Boot:
  1. Add AWS SDK v2 `software.amazon.awssdk:s3` to `pom.xml`.
  2. Set `STORAGE_MODE=s3` and `S3_BUCKET_NAME=<bucket>` in `application-prod.properties`.
  3. Extend `ResumeStorageService` to call `S3Client.putObject` / `getObject` (uses the EC2 IAM Role automatically).

## Step 5: Build & Deploy Spring Boot on EC2
1. Package locally:
   ```bash
   ./mvnw clean package -DskipTests
   ```
2. Launch Amazon Linux 2023 EC2 (`t3.small` recommended for Java 21 + Spring Boot) with `PlacementPortalEC2Role`.
3. Install Java 21:
   ```bash
   sudo dnf install -y java-21-amazon-corretto
   ```
4. Upload JAR via `scp` and run with environment variables (use systemd in real prod):
   ```bash
   export SPRING_PROFILES_ACTIVE=prod
   export RDS_ENDPOINT=<your-rds-endpoint>
   export DB_USERNAME=<db-user>
   export DB_PASSWORD=<db-password>
   export JWT_SECRET=<base64-256bit-secret>
   export ADMIN_EMAIL=<admin-email>
   export ADMIN_PASSWORD=<strong-admin-password>
   export CORS_ORIGINS=https://your-domain.com

   nohup java -jar placementportal-0.0.1-SNAPSHOT.jar > app.log 2>&1 &
   ```
5. Verify health endpoint:
   ```bash
   curl http://localhost:8080/api/health
   ```

## Step 6: ALB, CloudFront, Route 53 & CloudWatch
- **ALB:** Target group pointing to EC2 port `8080`, health check path `/api/health`. Attach ACM TLS certificate for HTTPS.
- **CloudFront:** Origin pointing to ALB/EC2 (or S3 for decoupled static frontend). Enforces HTTPS & edge caching.
- **Route 53:** Alias record pointing your domain to CloudFront / ALB.
- **CloudWatch:** Install CloudWatch Agent for `app.log`, add CPU > 75% and 5xx error alarms.
- **CloudTrail:** Keep enabled for account-level audit logging.

## Cost-Saving Demo Tip
For a student portfolio demo, start with **EC2 + RDS + S3** only, then add **ALB + CloudFront + Route 53 + Auto Scaling** once you're ready to showcase them, and tear down idle EC2/RDS/ALB resources afterward.
