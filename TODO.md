# TODO List

## Fix Application Startup Issues

### Issues:
1. data.sql INSERT statements for users are missing `failed_attempts` column
2. Application fails to start due to NULL not allowed for FAILED_ATTEMPTS column

### Tasks:
- [ ] Fix src/main/resources/data.sql - add failed_attempts column to all INSERT statements for users

### Verification:
- [ ] Run the application to verify it starts successfully
- [ ] Check H2 console is accessible at /h2-console
- [ ] Check Swagger UI is accessible
