<?php
require_once __DIR__ . '/../config/Database.php';

class ContactService {
    private $conn;
    private $table = "contact";

    public function __construct() {
        $db = new Database();
        $this->conn = $db->getConnection();
    }

    public function insert($name, $phone, $source = "mobile") {
        $query = "INSERT INTO " . $this->table . " (name, phone, source) VALUES (:name, :phone, :source)";
        $stmt = $this->conn->prepare($query);
        
        $stmt->bindParam(":name", $name);
        $stmt->bindParam(":phone", $phone);
        $stmt->bindParam(":source", $source);

        return $stmt->execute();
    }

    public function getAll() {
        $query = "SELECT * FROM " . $this->table . " ORDER BY created_at DESC";
        $stmt = $this->conn->prepare($query);
        $stmt->execute();
        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }

    public function search($keyword) {
        $query = "SELECT * FROM " . $this->table . " 
                  WHERE name LIKE :keyword OR phone LIKE :keyword 
                  ORDER BY name ASC";
        $stmt = $this->conn->prepare($query);
        $search = "%{$keyword}%";
        $stmt->bindParam(":keyword", $search);
        $stmt->execute();
        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }
}
?>