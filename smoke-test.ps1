# End-to-end smoke test for the Utility Billing System.
$ErrorActionPreference = "Stop"
$base = "http://localhost:8001"
function J($obj) { $obj | ConvertTo-Json -Depth 8 }
function Hdr($t) { @{ Authorization = "Bearer $t"; "Content-Type" = "application/json" } }

Write-Host "== 1. Login as ADMIN ==" -ForegroundColor Cyan
$admin = Invoke-RestMethod -Uri "$base/api/auth/login" -Method Post -ContentType "application/json" -Body (J @{ email="admin@wasac.rw"; password="Admin@123" })
Write-Host "admin roles: $($admin.roles)"
$at = $admin.token

Write-Host "== 2. Create customer (ADMIN) ==" -ForegroundColor Cyan
$cust = Invoke-RestMethod -Uri "$base/api/customers" -Method Post -Headers (Hdr $at) -Body (J @{ fullName="Jean Bosco"; nationalId="1199080012345678"; email="bosco@example.rw"; phoneNumber="0788123456"; address="Kigali, Gasabo" })
Write-Host "customer id: $($cust.id)"

Write-Host "== 3. Create meter (ADMIN) ==" -ForegroundColor Cyan
$meter = Invoke-RestMethod -Uri "$base/api/meters" -Method Post -Headers (Hdr $at) -Body (J @{ meterNumber="WTR-0001"; meterType="WATER"; customerId=$cust.id; installationDate="2026-01-10" })
Write-Host "meter id: $($meter.id) number: $($meter.meterNumber)"

Write-Host "== 4. Login OPERATOR + capture reading ==" -ForegroundColor Cyan
$op = Invoke-RestMethod -Uri "$base/api/auth/login" -Method Post -ContentType "application/json" -Body (J @{ email="operator@wasac.rw"; password="Operator@123" })
$reading = Invoke-RestMethod -Uri "$base/api/readings" -Method Post -Headers (Hdr $op.token) -Body (J @{ meterId=$meter.id; previousReading=0; currentReading=40; readingDate="2026-06-01" })
Write-Host "reading id: $($reading.id) consumption: $($reading.consumption)"

Write-Host "== 4b. Try DUPLICATE reading (should fail) ==" -ForegroundColor Yellow
try {
  Invoke-RestMethod -Uri "$base/api/readings" -Method Post -Headers (Hdr $op.token) -Body (J @{ meterId=$meter.id; previousReading=40; currentReading=50; readingDate="2026-06-15" }) | Out-Null
  Write-Host "ERROR: duplicate was allowed!" -ForegroundColor Red
} catch { Write-Host "OK duplicate rejected: $($_.ErrorDetails.Message)" }

Write-Host "== 5. Login FINANCE + generate bill ==" -ForegroundColor Cyan
$fin = Invoke-RestMethod -Uri "$base/api/auth/login" -Method Post -ContentType "application/json" -Body (J @{ email="finance@wasac.rw"; password="Finance@123" })
$bill = Invoke-RestMethod -Uri "$base/api/bills/generate" -Method Post -Headers (Hdr $fin.token) -Body (J @{ readingId=$reading.id })
Write-Host "bill ref: $($bill.billReference)  total: $($bill.totalAmount)  status: $($bill.status)"
Write-Host "  consumptionCharge=$($bill.consumptionCharge) service=$($bill.serviceCharge) vat=$($bill.vatAmount)"

Write-Host "== 6. Approve bill ==" -ForegroundColor Cyan
$bill = Invoke-RestMethod -Uri "$base/api/bills/$($bill.id)/approve" -Method Post -Headers (Hdr $fin.token)
Write-Host "status: $($bill.status)"

Write-Host "== 7. Partial payment ==" -ForegroundColor Cyan
$p1 = Invoke-RestMethod -Uri "$base/api/payments" -Method Post -Headers (Hdr $fin.token) -Body (J @{ billReference=$bill.billReference; amountPaid=5000; paymentMethod="MOBILE_MONEY" })
Write-Host "after partial: balance=$($p1.balanceAfter) status=$($p1.billStatus)"

Write-Host "== 8. Full payment (remaining) ==" -ForegroundColor Cyan
$remaining = $bill.totalAmount - 5000
$p2 = Invoke-RestMethod -Uri "$base/api/payments" -Method Post -Headers (Hdr $fin.token) -Body (J @{ billReference=$bill.billReference; amountPaid=$remaining; paymentMethod="CASH" })
Write-Host "after full: balance=$($p2.balanceAfter) status=$($p2.billStatus)"

Write-Host "== 9. Notifications (created by DB triggers) ==" -ForegroundColor Cyan
$notes = Invoke-RestMethod -Uri "$base/api/notifications/customer/$($cust.id)" -Method Get -Headers (Hdr $fin.token)
foreach ($n in $notes) { Write-Host "  [$($n.notificationType)] $($n.message)" }

Write-Host "== DONE ==" -ForegroundColor Green
