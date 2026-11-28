# Future Home Customization System - Database Migrations

## Overview

This directory contains database migration scripts for the Future Home Customization System, which adds real-time 3D customization capabilities to the platform.

## Migration Files

### V2_0_0__customization_system.sql
Main migration script that creates the complete database schema for the customization system.

**Creates:**
- `customizations` table - Stores user customizations for houses
- `presets` table - Stores reusable customization presets
- `share_links` table - Manages shareable customization links
- Additional columns in `houses` table for 3D model support
- Indexes for optimal query performance
- Triggers for automatic timestamp updates
- Stored procedures for common operations

### V2_0_0_rollback__customization_system.sql
Rollback script to undo all changes made by the main migration if needed.

## Database Schema

### Customizations Table
Stores individual user customizations for houses.

```sql
- id (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- house_id (BIGINT, FOREIGN KEY -> houses.id)
- user_id (BIGINT, FOREIGN KEY -> users.id)
- name (VARCHAR(255))
- description (TEXT)
- customization_data (JSON) - Stores the actual customization data
- thumbnail_url (VARCHAR(500))
- is_shared (BOOLEAN, DEFAULT FALSE)
- created_at (TIMESTAMP)
- updated_at (TIMESTAMP)
```

### Presets Table
Stores reusable customization templates that can be shared publicly or privately.

```sql
- id (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- name (VARCHAR(100))
- description (VARCHAR(500))
- style (VARCHAR(50)) - e.g., 'modern', 'rustic', 'minimalist'
- category (VARCHAR(50)) - e.g., 'living-room', 'kitchen', 'bedroom'
- tags (JSON) - Array of searchable tags
- customizations (JSON) - The preset customization data
- thumbnail (VARCHAR(500))
- estimated_cost (DECIMAL(12,2))
- is_public (BOOLEAN, DEFAULT FALSE)
- author_id (BIGINT, FOREIGN KEY -> users.id)
- download_count (BIGINT, DEFAULT 0)
- rating (DECIMAL(3,2))
- rating_count (BIGINT, DEFAULT 0)
- created_at (TIMESTAMP)
- updated_at (TIMESTAMP)
```

### Share Links Table
Manages temporary shareable links for customizations.

```sql
- id (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- token (VARCHAR(128), UNIQUE) - The shareable token
- customization_id (BIGINT, FOREIGN KEY -> customizations.id)
- expires_at (TIMESTAMP)
- access_count (BIGINT, DEFAULT 0)
- last_accessed_at (TIMESTAMP)
- created_at (TIMESTAMP)
```

## Running Migrations

### Using Flyway (Recommended)
If your project uses Flyway for database migrations:

```bash
# Run migration
mvn flyway:migrate

# Check migration status
mvn flyway:info

# Rollback (if needed)
# Run the rollback script manually or use Flyway's undo feature
```

### Manual Execution
If running migrations manually:

```bash
# Connect to your MySQL database
mysql -u your_username -p your_database_name

# Run the migration script
source /path/to/V2_0_0__customization_system.sql

# To rollback (if needed)
source /path/to/V2_0_0_rollback__customization_system.sql
```

## Post-Migration Steps

After running the migration:

1. **Verify Tables Created**: Check that all tables and indexes were created successfully
2. **Test Stored Procedures**: Verify that the stored procedures work correctly
3. **Update Application Configuration**: Ensure your application properties are configured for the new schema
4. **Test Backend Services**: Run unit tests for the new service classes
5. **Populate Sample Data**: Optionally run the sample data inserts for testing

## Performance Considerations

The migration includes several optimizations:

- **Indexes**: Created on frequently queried columns
- **JSON Storage**: Efficient storage for complex customization data
- **Cascading Deletes**: Automatic cleanup of related records
- **Triggers**: Automatic timestamp management
- **Stored Procedures**: Optimized common operations

## Security Considerations

- Share links have expiration dates to prevent indefinite access
- Foreign key constraints ensure data integrity
- Access control should be enforced at the application level
- Consider encrypting sensitive customization data if needed

## Monitoring and Maintenance

Regular maintenance tasks:

1. **Cleanup Expired Share Links**: Use the `CleanupExpiredShareLinks()` procedure
2. **Monitor Table Sizes**: Keep an eye on JSON column sizes
3. **Index Maintenance**: Regularly analyze and optimize indexes
4. **Backup Strategy**: Ensure customization data is included in backups

## Troubleshooting

Common issues and solutions:

- **Foreign Key Errors**: Ensure referenced tables (houses, users) exist
- **JSON Column Issues**: Verify MySQL version supports JSON (5.7+)
- **Index Creation Fails**: Check for sufficient privileges
- **Migration Timeout**: Large datasets may require increased timeout values

## Support

For issues with the migration:

1. Check MySQL error logs
2. Verify database user permissions
3. Ensure MySQL version compatibility (5.7+ recommended)
4. Review the application logs for any related errors