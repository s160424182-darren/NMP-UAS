<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

$c = new mysqli("localhost", "root", "", "sisarasa_db");
if ($c->connect_errno) {
    $info = array(
        "result" => "ERROR",
        "message" => "Koneksi database gagal: " . $c->connect_error
    );
    echo json_encode($info);
    die();
}

$offers_array = array();

$sql = "SELECT * FROM offers ORDER BY id DESC";
$result = $c->query($sql);

if ($result && $result->num_rows > 0) {
    while ($row = $result->fetch_assoc()) {
        $offer_id = $row['id'];
        $items_array = array();
        
        $sql_items = "SELECT item_name, qty FROM offer_items WHERE offer_id = ?";
        $stmt = $c->prepare($sql_items);
        
        if ($stmt) {
            $stmt->bind_param("i", $offer_id);
            $stmt->execute();
            $result_items = $stmt->get_result();
            
            while ($item = $result_items->fetch_assoc()) {
                $items_array[] = array(
                    "item_name" => $item['item_name'],
                    "qty" => (string)$item['qty']
                );
            }
            $stmt->close();
        }

        $row['items'] = $items_array;
        
        $row['id'] = (int)$row['id'];
        $row['is_halal'] = (bool)$row['is_halal'];
        $row['is_available'] = (bool)$row['is_available'];
        $row['price'] = (int)$row['price'];
        $row['num_likes'] = (int)$row['num_likes'];

        $offers_array[] = $row;
    }
    
    $response = array(
        "result" => "SUCCESS",
        "data" => $offers_array
    );
    
    echo json_encode($response);
} else {
    $response = array(
        "result" => "SUCCESS",
        "data" => array()
    );
    echo json_encode($response);
}

$c->close();
?>