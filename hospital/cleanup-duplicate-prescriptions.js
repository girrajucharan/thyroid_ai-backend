// MongoDB script to clean up duplicate prescriptions
// Run this in MongoDB shell or MongoDB Compass

// Connect to your database
use hospitalDB;

// Find duplicate prescriptions by appointmentId
db.prescriptions.aggregate([
    {
        $group: {
            _id: "$appointment_id",
            count: { $sum: 1 },
            docs: { $push: { id: "$_id", createdAt: "$created_at" } }
        }
    },
    {
        $match: {
            count: { $gt: 1 }
        }
    }
]).forEach(function(doc) {
    console.log("Found " + doc.count + " prescriptions for appointment: " + doc._id);
    
    // Sort by createdAt descending to keep the most recent one
    doc.docs.sort(function(a, b) {
        return new Date(b.createdAt) - new Date(a.createdAt);
    });
    
    // Keep the first (most recent) one, delete the rest
    for (var i = 1; i < doc.docs.length; i++) {
        console.log("  Deleting duplicate prescription ID: " + doc.docs[i].id);
        db.prescriptions.deleteOne({ _id: doc.docs[i].id });
    }
});

console.log("Cleanup completed!");

// Optionally, create an index to prevent future duplicates
db.prescriptions.createIndex({ "appointment_id": 1 }, { unique: true, sparse: true });
console.log("Created unique index on appointment_id to prevent future duplicates");
