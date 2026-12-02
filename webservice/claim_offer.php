<?php
require_once "db.php";

$user_id = isset($_POST["user_id"]) ? (int) $_POST["user_id"] : 0;
$offer_id = isset($_POST["offer_id"]) ? (int) $_POST["offer_id"] : 0;

if ($user_id <= 0 || $offer_id <= 0) {
    echo json_encode(array(
        "result" => "ERROR",
        "message" => "user_id dan offer_id wajib diisi"
    ));
    die();
}

try {
    $sqlCheck = "SELECT id FROM claims WHERE user_id = ? AND offer_id = ? LIMIT 1";
    $stmtCheck = $c->prepare($sqlCheck);
    $stmtCheck->bind_param("ii", $user_id, $offer_id);
    $stmtCheck->execute();
    $resCheck = $stmtCheck->get_result();

    if ($resCheck->num_rows > 0) {
        echo json_encode(array(
            "result" => "ERROR",
            "message" => "Kamu sudah pernah mengklaim paket ini"
        ));
        die();
    }

    $sql = "INSERT INTO claims (user_id, offer_id) VALUES (?, ?)";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("ii", $user_id, $offer_id);
    $stmt->execute();

    $sqlUpdate = "UPDATE offers SET is_available = 0 WHERE id = ?";
    $stmtUpdate = $c->prepare($sqlUpdate);
    $stmtUpdate->bind_param("i", $offer_id);
    $stmtUpdate->execute();

    echo json_encode(array(
        "result" => "SUCCESS",
        "message" => "Paket berhasil diklaim! Silakan ambil sesuai jadwal toko."
    ));
} catch (Exception $e) {
    echo json_encode(array(
        "result" => "ERROR",
        "message" => $e->getMessage()
    ));
}
