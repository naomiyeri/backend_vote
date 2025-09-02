$token = "efbfef8a-a04a-4676-afab-3a32b6781513"
$url = "http://localhost:8080/api/auth/validate?token=$token"

try {
    $response = Invoke-WebRequest -Uri $url -Method GET
    Write-Host "Status: $($response.StatusCode)"
    Write-Host "Response: $($response.Content)"
} catch {
    Write-Host "Error: $($_.Exception.Message)"
    if ($_.Exception.Response) {
        Write-Host "Status: $($_.Exception.Response.StatusCode)"
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response Body: $responseBody"
    }
}

