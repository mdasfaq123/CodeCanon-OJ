<?php
require 'config.php';
if ($_SERVER['REQUEST_METHOD'] !== 'POST') json_out(['success' => false, 'message' => 'POST only'], 405);

$sid = (int)input('student_id');
$oly = input('olympiad_name');
$fee = (float)input('fee');

if ($sid <= 0 || !$oly || $fee <= 0) json_out(['success' => false, 'message' => 'Invalid data'], 400);

$chk = db()->prepare('SELECT id FROM students WHERE id = ?');
$chk->execute([$sid]);
if (!$chk->fetch()) json_out(['success' => false, 'message' => 'Student not found'], 404);

try {
    db()->prepare('INSERT INTO olympiad_registrations (student_id, olympiad_name, fee) VALUES (?, ?, ?)')
        ->execute([$sid, $oly, $fee]);
} catch (PDOException $e) {
    if ($e->getCode() === '23000') {
        json_out(['success' => false, 'message' => 'Already registered for this olympiad'], 409);
    }
    throw $e;
}

json_out([
    'success'         => true,
    'registration_id' => (int)db()->lastInsertId(),
    'message'         => 'Registration saved, payment pending',
]);
