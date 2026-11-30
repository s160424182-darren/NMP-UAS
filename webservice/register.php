<?php
require_once "db.php";

$fullname = isset($_POST["fullname"]) ? trim($_POST["fullname"]) : "";
$email = isset($_POST["email"]) ? trim($_POST["email"]) : "";
$password = isset($_POST["password"]) ? trim($_POST["password"]) : "";
$phone = isset($_POST["phone"]) ? trim($_POST["phone"]) : "";

if ($fullname === "" || $email === "" || $password === "" || $phone === "") {
    echo json_encode(array(
        "result" => "ERROR",
        "message" => "Semua field wajib diisi"
    ));
    die();
}

try {
    $checkSql = "SELECT id FROM users WHERE email = ? LIMIT 1";
    $checkStmt = $c->prepare($checkSql);
    $checkStmt->bind_param("s", $email);
    $checkStmt->execute();
    $checkResult = $checkStmt->get_result();

    if ($checkResult->num_rows > 0) {
        echo json_encode(array(
            "result" => "ERROR",
            "message" => "Email sudah terdaftar"
        ));
        die();
    }

    $hashedPassword = password_hash($password, PASSWORD_DEFAULT);

    $insertSql = "INSERT INTO users (fullname, email, password, phone) VALUES (?, ?, ?, ?)";
    $insertStmt = $c->prepare($insertSql);
    $insertStmt->bind_param("ssss", $fullname, $email, $hashedPassword, $phone);
    $insertStmt->execute();

    echo json_encode(array(
        "result" => "SUCCESS",
        "message" => "Registrasi berhasil"
    ));
} catch (Exception $e) {
    echo json_encode(array(
        "result" => "ERROR",
        "message" => $e->getMessage()
    ));
}
?>