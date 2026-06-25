$content = Get-Content 'd:\Study\projectWrokSpace\wenZhouBank\doc_extracted\word\document.xml' -Raw
$matches = [regex]::Matches($content, '<w:t[^>]*>([^<]*)</w:t>', [System.Text.RegularExpressions.RegexOptions]::IgnoreCase)
$result = @()
foreach ($match in $matches) {
    $result += $match.Groups[1].Value
}
$result | Out-File 'd:\Study\projectWrokSpace\wenZhouBank\doc_text.txt' -Encoding utf8