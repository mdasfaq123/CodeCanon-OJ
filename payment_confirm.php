<?php
// Called by the payment gateway (server-to-server) after a successful payment.
require 'config.php';
if ($_SERVER['REQUEST_METHOD'] !== 'POST') json_out(['success' => false, 'message' => 'POST only'], 405);
if (!hash_equals(PAYMENT_SECRET, input('secret'))) json_out(['success' => false, 'message' => 'Unauthorized'], 401);

$rid = (int)input('registration_id');
$txn = input('transaction_id');

$stmt = db()->prepare('SELECT r.id, r.olympiad_name, r.fee, r.payment_status, s.full_name, s.email
                       FROM olympiad_registrations r JOIN students s ON s.id = r.student_id
                       WHERE r.id = ?');
$stmt->execute([$rid]);
$reg = $stmt->fetch();
if (!$reg) json_out(['success' => false, 'message' => 'Registration not found'], 404);
if ($reg['payment_status'] === 'paid') json_out(['success' => true, 'message' => 'Already confirmed']);

db()->prepare("UPDATE olympiad_registrations SET payment_status = 'paid', transaction_id = ?, paid_at = NOW() WHERE id = ?")
    ->execute([$txn, $rid]);

$subject = 'CodeCanon OJ - Registration Confirmed';
$body = "Dear {$reg['full_name']},\n\n"
      . "Your registration for {$reg['olympiad_name']} is confirmed.\n"
      . "Registration ID: {$rid}\n"
      . "Transaction ID: {$txn}\n"
      . "Amount paid: {$reg['fee']} BDT\n\n"
      . "Thank you,\nCodeCanon OJ - MU Programming Olympiad";
$headers = 'From: ' . MAIL_FROM . "\r\nContent-Type: text/plain; charset=UTF-8";

$sent = mail($reg['email'], $subject, $body, $headers);
db()->prepare('UPDATE olympiad_registrations SET confirmation_sent = ? WHERE id = ?')
    ->execute([$sent ? 1 : 0, $rid]);

json_out(['success' => true, 'message' => 'Payment confirmed', 'email_sent' => $sent]);
