$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080/api'
function Call-Api($method, $path, $body = $null, $token = $null) {
  $headers = @{}
  if ($token) { $headers.Authorization = "Bearer $token" }
  $args = @{ Method = $method; Uri = "$base$path"; Headers = $headers; ContentType = 'application/json' }
  if ($null -ne $body) { $args.Body = ($body | ConvertTo-Json -Depth 10) }
  try { return Invoke-RestMethod @args }
  catch { Write-Host "Request failed: $method $path" -ForegroundColor Red; if ($_.ErrorDetails.Message) { Write-Host $_.ErrorDetails.Message }; throw }
}
Write-Host '1) Logging in as demo instructor...' -ForegroundColor Cyan
$instructor = Call-Api POST '/auth/login' @{ email='instructor@academiax.local'; password='ChangeMe!Instructor2026' }
$it = $instructor.token
if (-not $it) { $it = $instructor.accessToken }
if (-not $it) { throw 'Could not find JWT token in instructor login response.' }
Write-Host '2) Creating a demo course...' -ForegroundColor Cyan
$today = Get-Date
$courseBody = @{ code=('DEMO-' + (Get-Random -Minimum 1000 -Maximum 9999)); title='Demo: Cloud Computing'; description='Course used for the AcademiaX end-to-end demonstration'; instructor='Demo Instructor'; capacity=1; tuition=1250.00; deadline=$today.AddDays(7).ToString('yyyy-MM-dd'); startDate=$today.AddDays(14).ToString('yyyy-MM-dd'); endDate=$today.AddDays(60).ToString('yyyy-MM-dd') }
$course = Call-Api POST '/courses' $courseBody $it
Write-Host "Created course: $($course.title) | ID: $($course.id) | Tuition: $($course.tuition)" -ForegroundColor Green
Write-Host '3) Registering a fresh student account...' -ForegroundColor Cyan
$studentEmail = ('student' + (Get-Random -Minimum 10000 -Maximum 99999) + '@example.com')
$studentPassword = 'StudentDemo!2026'
try { $student = Call-Api POST '/auth/register' @{ name='Demo Student'; email=$studentEmail; password=$studentPassword; role='STUDENT' } }
catch { throw 'Student registration failed. If this email already exists, run the script again.' }
$st = $student.token
if (-not $st) { $st = $student.accessToken }
if (-not $st) { $login = Call-Api POST '/auth/login' @{ email=$studentEmail; password=$studentPassword }; $st=$login.token; if(-not $st){$st=$login.accessToken} }
Write-Host "Student account: $studentEmail" -ForegroundColor Green
Write-Host '4) Listing courses through the API Gateway...' -ForegroundColor Cyan
$catalog = Call-Api GET '/courses'
$catalog | Select-Object id,code,title,capacity,availableSeats,tuition,status | Format-Table -AutoSize
Write-Host '5) Enrolling student in the created course...' -ForegroundColor Cyan
$enrollment = Call-Api POST '/enrollments' @{ courseId=$course.id } $st
Write-Host "Enrollment status: $($enrollment.status) | ID: $($enrollment.id) | Tuition: $($enrollment.tuition)" -ForegroundColor Green
Write-Host '6) Simulating a successful tuition payment...' -ForegroundColor Cyan
$payment = Call-Api POST '/payments' @{ enrollmentId=$enrollment.id; demoOutcome='SUCCESS' } $st
Write-Host "Payment status: $($payment.status) | Amount: $($payment.amount) | Reference: $($payment.reference)" -ForegroundColor Green
Write-Host '7) Verifying enrollment status after payment...' -ForegroundColor Cyan
$mine = Call-Api GET '/enrollments/me' $null $st
$mine | Select-Object id,courseTitle,status,tuition,createdAt | Format-Table -AutoSize
Write-Host '8) Testing duplicate enrollment protection (expected HTTP 409)...' -ForegroundColor Cyan
try { $duplicate = Call-Api POST '/enrollments' @{ courseId=$course.id } $st; Write-Warning 'Unexpected: duplicate enrollment was accepted.' }
catch { Write-Host 'PASS: duplicate enrollment was rejected.' -ForegroundColor Green }
Write-Host '9) Testing full-capacity rejection with a second student (expected HTTP 409)...' -ForegroundColor Cyan
$secondEmail = ('student' + (Get-Random -Minimum 10000 -Maximum 99999) + '@example.com')
$second = Call-Api POST '/auth/register' @{ name='Second Demo Student'; email=$secondEmail; password=$studentPassword; role='STUDENT' }
$secondToken = $second.token
try { $full = Call-Api POST '/enrollments' @{ courseId=$course.id } $secondToken; Write-Warning 'Unexpected: enrollment succeeded despite full capacity.' }
catch { Write-Host 'PASS: full course rejected the second student.' -ForegroundColor Green }
Write-Host '10) Testing unauthenticated protected route (expected HTTP 401)...' -ForegroundColor Cyan
try { Invoke-RestMethod -Method Get -Uri "$base/enrollments/me" | Out-Null; Write-Warning 'Unexpected: unauthenticated request succeeded.' }
catch { Write-Host 'PASS: unauthenticated request was rejected.' -ForegroundColor Green }
Write-Host "`nDEMO COMPLETE. Login to the frontend at http://localhost:5173 using $studentEmail / $studentPassword" -ForegroundColor Green
Write-Host 'Instructor: instructor@academiax.local / ChangeMe!Instructor2026'
Write-Host 'Admin: admin@academiax.local / ChangeMe!Admin2026'
