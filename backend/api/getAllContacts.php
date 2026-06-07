<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

require_once __DIR__ . '/../service/ContactService.php';

$service = new ContactService();
$contacts = $service->getAll();

echo json_encode($contacts);
?>