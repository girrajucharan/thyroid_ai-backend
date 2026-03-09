// MongoDB Script to Create Admin User
// Run this script in MongoDB Compass or MongoDB Shell

// Connect to your database first
// use hospital_db

// 1. Create User document with ADMIN role
// Password: Admin@123 (BCrypt encoded)
db.users.insertOne({
  "_id": ObjectId(),
  "email": "admin@hospital.com",
  "password": "$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRdt/Uaxef1h/F.QfVddwfzBi4y",
  "role": "ROLE_ADMIN",
  "isActive": true,
  "created_at": new Date(),
  "updated_at": new Date(),
  "_class": "com.hospital.entity.User"
});

// 2. Create Admin Profile document
db.admin.insertOne({
  "_id": ObjectId(),
  "firstName": "Admin",
  "lastName": "User",
  "email": "admin@hospital.com",
  "phoneNumber": "1234567890",
  "_class": "com.hospital.entity.Admin"
});

print("Admin user created successfully!");
print("Email: admin@hospital.com");
print("Password: Admin@123");
