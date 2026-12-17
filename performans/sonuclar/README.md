# Performans Test Sonuçları

JMeter yük testini canlı servise karşı çalıştırdıktan sonra oluşan `.csv` sonuç dosyasını
ve HTML rapor ekran görüntülerini bu klasöre ekleyin:

```bash
jmeter -n -t performans/bankaccount-yuk-testi.jmx -l performans/sonuclar/sonuc.csv -e -o performans/sonuclar/html
```
