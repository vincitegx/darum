-- Check if database exists, create if not
SELECT 'CREATE DATABASE darum'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'darum')\gexec;

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE darum TO postgres;