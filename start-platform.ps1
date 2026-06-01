$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$Java = "C:\Users\User\.jdks\openjdk-25\bin\java.exe"
$Mvn = "C:\Users\User\.m2\wrapper\dists\apache-maven-3.9.6-bin\439sdfsg2nbdob9ciift5h5nse\apache-maven-3.9.6\bin\mvn.cmd"
$LogsDir = Join-Path $ProjectRoot "logs"

$env:JAVA_HOME = "C:\Users\User\.jdks\openjdk-25"
New-Item -ItemType Directory -Force -Path $LogsDir | Out-Null

Write-Host "Building project..."
Set-Location $ProjectRoot
& $Mvn -q -DskipTests package
if ($LASTEXITCODE -ne 0) { throw "Maven build failed" }

$services = @(
    @{ Name = "user-service"; Jar = "user-service\target\user-service-1.0-SNAPSHOT.jar"; Profile = "dev" },
    @{ Name = "product-service"; Jar = "product-service\target\product-service-1.0-SNAPSHOT.jar"; Profile = "dev" },
    @{ Name = "cart-service"; Jar = "cart-service\target\cart-service-1.0-SNAPSHOT.jar"; Profile = "dev" },
    @{ Name = "order-service"; Jar = "order-service\target\order-service-1.0-SNAPSHOT.jar"; Profile = "dev" },
    @{ Name = "api-gateway"; Jar = "api-gateway\target\api-gateway-1.0-SNAPSHOT.jar"; Profile = $null }
)

foreach ($service in $services) {
    $jarPath = Join-Path $ProjectRoot $service.Jar
    if (-not (Test-Path $jarPath)) {
        throw "Jar not found: $jarPath"
    }

    $argList = "-jar `"$jarPath`""
    if ($service.Profile) {
        $argList += " --spring.profiles.active=$($service.Profile)"
    }

    Write-Host "Starting $($service.Name)..."
    Start-Process -FilePath $Java `
        -ArgumentList $argList `
        -RedirectStandardOutput (Join-Path $LogsDir "$($service.Name).out") `
        -RedirectStandardError (Join-Path $LogsDir "$($service.Name).err") `
        -WindowStyle Hidden
    Start-Sleep -Seconds 6
}

Write-Host ""
Write-Host "Platform started:"
Write-Host "  API: http://localhost:8080/api/products"
Write-Host "  Swagger: http://localhost:8081/swagger-ui.html"
Write-Host "  Users: admin/password, user/password"
Write-Host "  Logs: $LogsDir"
