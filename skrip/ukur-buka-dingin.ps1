# MT-2: ukur pembukaan dingin Dapur Sebulan di satu HP lewat adb, tanpa Macrobenchmark.
# Aplikasi dibuka dari keadaan mati sebanyak -Kali kali; yang dicatat adalah "Fully drawn" dari
# Android, yaitu saat isi layar pertama (Hari Ini atau Pertanyaan Awal) sudah tampil.
# Contoh: .\skrip\ukur-buka-dingin.ps1 -Serial <serial dari adb devices>
param(
    [Parameter(Mandatory = $true)][string]$Serial,
    [int]$Kali = 10,
    [int]$BatasMs = 3000
)

$ErrorActionPreference = 'Stop'
$paket = 'io.github.chandrasyahputra898.dapur'
$adb = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
if (-not (Test-Path $adb)) { $adb = 'adb' }

function Invoke-Adb { & $adb -s $Serial @args }

if (-not (Invoke-Adb shell pm list packages $paket | Select-String -SimpleMatch "package:$paket")) {
    throw "Dapur Sebulan belum terpasang di $Serial."
}

$hasil = @()
for ($i = 1; $i -le $Kali; $i++) {
    Invoke-Adb shell am force-stop $paket | Out-Null
    Start-Sleep -Seconds 2
    Invoke-Adb logcat -c | Out-Null
    Invoke-Adb shell am start -W -n "$paket/.MainActivity" | Out-Null
    $ms = $null
    for ($tunggu = 0; $tunggu -lt 20 -and $null -eq $ms; $tunggu++) {
        Start-Sleep -Milliseconds 500
        $baris = Invoke-Adb logcat -d | Select-String -SimpleMatch "Fully drawn $paket" | Select-Object -Last 1
        if ($baris -and $baris.Line -match '\+(?:(\d+)s)?(\d+)ms') {
            $ms = [int]$Matches[2]
            if ($Matches[1]) { $ms += 1000 * [int]$Matches[1] }
        }
    }
    if ($null -eq $ms) { throw "Pembukaan ke-$i tidak melaporkan Fully drawn dalam 10 detik." }
    Write-Output ("Pembukaan {0}: {1} ms" -f $i, $ms)
    $hasil += $ms
}

$urut = $hasil | Sort-Object
$tengah = if ($urut.Count % 2) { $urut[[int][math]::Floor($urut.Count / 2)] } else { ($urut[$urut.Count / 2 - 1] + $urut[$urut.Count / 2]) / 2 }
Write-Output ("Nilai tengah: {0} ms (batas {1} ms)" -f $tengah, $BatasMs)
if ($tengah -gt $BatasMs) {
    Write-Output 'MT-2 GAGAL.'
    exit 1
}
Write-Output 'MT-2 lulus.'
