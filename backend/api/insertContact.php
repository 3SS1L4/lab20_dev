<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");

require_once __DIR__ . '/../service/ContactService.php';

$data = json_decode(file_get_contents("php://input"));

if(!empty($data->name) && !empty($data->phone)) {
    $service = new ContactService();
    if($service->insert($data->name, $data->phone, $data->source ?? 'mobile')) {
        http_response_code(201);
        echo json_encode(["success" => true, "message" => "Contact added."]);
    } else {
        http_response_code(503);
        echo json_encode(["success" => false, "message" => "Unable to add contact."]);
    }
} else {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Incomplete data."]);
}
?>