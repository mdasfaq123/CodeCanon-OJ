<?php
// ---- Edit these for your server ----
define('DB_HOST', 'localhost');
define('DB_NAME', 'codecanon_oj');
define('DB_USER', 'root');
define('DB_PASS', '');
define('MAIL_FROM', 'noreply@codecanon-oj.example');
define('PAYMENT_SECRET', 'change-this-long-random-secret'); // shared with payment gateway

function db(): PDO {
    static $pdo = null;
    if (!$pdo) {
        $pdo = new PDO(
            'mysql:host=' . DB_HOST . ';dbname=' . DB_NAME . ';charset=utf8mb4',
            DB_USER, DB_PASS,
            [PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
             PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC]
        );
    }
    return $pdo;
}

function json_out(array $data, int $code = 200): void {
    http_response_code($code);
    header('Content-Type: application/json; charset=utf-8');
    echo json_encode($data);
    exit;
}

function input(string $key): string {
    return trim($_POST[$key] ?? '');
}
