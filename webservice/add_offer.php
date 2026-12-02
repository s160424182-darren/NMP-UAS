<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

$c = new mysqli("localhost", "root", "", "sisarasa_db");

if ($c->connect_errno) {
    $info = array("result" => "ERROR", "message" => "Koneksi gagal");
    echo json_encode($info);
    die();
}

if (isset($_POST['title']) && isset($_POST['merchant_name'])) {
    $title = $_POST['title'];
    $merchant_name = $_POST['merchant_name'];
    $category = $_POST['category'];
    $pickup_method = $_POST['pickup_method'];
    $is_halal = isset($_POST['is_halal']) ? (int)$_POST['is_halal'] : 0;
    $is_available = isset($_POST['is_available']) ? (int)$_POST['is_available'] : 1;
    $price = (int)$_POST['price'];
    $expired_date = $_POST['expired_date'];
    $description = $_POST['description'];
    $address = $_POST['address'];
    $phone = $_POST['phone'];
    $image_url = $_POST['image_url'];
    $num_likes = 0;
    $items_string = isset($_POST['items']) ? $_POST['items'] : "";

    $sql = "INSERT INTO offers (title, merchant_name, category, pickup_method, is_halal, is_available, price, expired_date, description, address, phone, image_url, num_likes) 
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    $stmt = $c->prepare($sql);

    if ($stmt) {
        $stmt->bind_param(
            "ssssiiisssssi",
            $title,
            $merchant_name,
            $category,
            $pickup_method,
            $is_halal,
            $is_available,
            $price,
            $expired_date,
            $description,
            $address,
            $phone,
            $image_url,
            $num_likes
        );

        if ($stmt->execute()) {
            $new_offer_id = $c->insert_id;

            if (!empty($items_string)) {
                $items_arr = explode(",", $items_string);

                $sql_item = "INSERT INTO offer_items (offer_id, item_name, qty) VALUES (?, ?, ?)";
                $stmt_item = $c->prepare($sql_item);

                if ($stmt_item) {
                    foreach ($items_arr as $item) {
                        $parts = explode("-", trim($item), 2);
                        $item_name = trim($parts[0]);
                        $qty = (isset($parts[1]) && trim($parts[1]) !== "") ? trim($parts[1]) : "1";
                        if (!empty($item_name)) {
                            $stmt_item->bind_param("iss", $new_offer_id, $item_name, $qty);
                            $stmt_item->execute();
                        }
                    }
                    $stmt_item->close();
                }
            }

            $info = array(
                "result" => "SUCCESS",
                "message" => "Offer added successfully",
                "new_id" => $new_offer_id
            );
        } else {
            $info = array("result" => "ERROR", "message" => "Gagal insert data: " . $stmt->error);
        }
        $stmt->close();
    } else {
        $info = array("result" => "ERROR", "message" => "Query gagal disiapkan");
    }
} else {
    $info = array("result" => "ERROR", "message" => "Data form tidak lengkap");
}

echo json_encode($info);
$c->close();
