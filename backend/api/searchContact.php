<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

require_once __DIR__ . '/../service/ContactService.php';

$keyword = $_GET['keyword'] ?? '';

if(!empty($keyword)) {
    $service = new ContactService();
    $contacts = $service->search($keyword);
    echo json_encode($contacts);
} else {
    echo json_encode([]);
}
?>