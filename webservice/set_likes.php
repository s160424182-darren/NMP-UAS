<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

$c = new mysqli("localhost", "root", "", "sisarasa_db");

if ($c->connect_errno) {
    $info = array("result" => "ERROR", "message" => "Koneksi gagal");
    echo json_encode($info);
    die();
}

if (isset($_POST['id'])) {
    $id = (int) $_POST['id'];
    
    $sql = "UPDATE offers SET num_likes = num_likes + 1 WHERE id = ?";
    $stmt = $c->prepare($sql);
    
    if ($stmt) {
        $stmt->bind_param("i", $id);
        $stmt->execute();
        
        if ($stmt->affected_rows > 0) {
            $info = array(
                "result" => "SUCCESS",
                "message" => "likes updated"
            );
        } else {
            $info = array(
                "result" => "ERROR",
                "message" => "ID tidak ditemukan"
            );
        }
        $stmt->close();
    } else {
        $info = array("result" => "ERROR", "message" => "Query gagal disiapkan");
    }
} else {
    $info = array("result" => "ERROR", "message" => "id is required");
}

echo json_encode($info);
$c->close();
?>