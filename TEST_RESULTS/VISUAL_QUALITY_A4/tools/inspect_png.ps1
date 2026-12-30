param([string]$File)
Add-Type -AssemblyName System.Drawing
if (-not (Test-Path -LiteralPath $File)) { Write-Output 'MISSING'; exit 2 }
$img = [System.Drawing.Image]::FromFile($File)
$w = $img.Width; $h = $img.Height
Write-Output ("file=$File dims=${w}x${h}")
$bmp = New-Object System.Drawing.Bitmap $img
$img.Dispose()

$set = @{}; $sumR = 0; $sumG = 0; $sumB = 0; $n = 0; $bright = 0; $dark = 0
for ($y = 8; $y -lt $h; $y += 6) {
  for ($x = 8; $x -lt $w; $x += 6) {
    $c = $bmp.GetPixel($x, $y)
    $set["$($c.R),$($c.G),$($c.B)"] = 1
    $sumR += $c.R; $sumG += $c.G; $sumB += $c.B; $n++
    $l = 0.299 * $c.R + 0.587 * $c.G + 0.114 * $c.B
    if ($l -gt 180) { $bright++ } elseif ($l -lt 60) { $dark++ }
  }
}
Write-Output ("sampled=$n distinct=$($set.Count) avgRGB=$([int]($sumR/$n)),$([int]($sumG/$n)),$([int]($sumB/$n)) bright%=$([math]::Round(100*$bright/$n,1)) dark%=$([math]::Round(100*$dark/$n,1))")

foreach ($band in @(@(0.10, 'top'), @(0.45, 'mid'), @(0.85, 'bottom'))) {
  $yy = [int]($h * $band[0]); $r2 = 0; $g2 = 0; $b2 = 0; $k = 0
  for ($x = 20; $x -lt $w - 20; $x += 20) {
    $c = $bmp.GetPixel($x, $yy)
    $r2 += $c.R; $g2 += $c.G; $b2 += $c.B; $k++
  }
  Write-Output ("band $($band[1]) y=$yy avg=$([int]($r2/$k)),$([int]($g2/$k)),$([int]($b2/$k))")
}

$hot = @{}; $hp = $h - 30
for ($x = [int]($w/2 - 200); $x -lt [int]($w/2 + 200); $x += 3) {
  $c = $bmp.GetPixel($x, $hp); $hot["$($c.R),$($c.G),$($c.B)"] = 1
}
Write-Output ("hotbarStripDistinct=$($hot.Count)")
$bmp.Dispose()
