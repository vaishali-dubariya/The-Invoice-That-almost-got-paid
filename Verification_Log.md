# Verification Log

How I checked: before each upload I wrote what I expected. After the upload I compared every field with the original PDF by hand

## Test 1: Clean invoice
- File: Sample_Invoice_001.pdf
- Expected: SAFE
- Tool result: SAFE, "No problems found"
- Anything wrong? No. Vendor TECHNOVA SOLUTIONS, number TEST-2026-001, dates, both line items, subtotal 9000, tax 1620 and total 10620 all match the PDF.
- How I checked: compared each field on screen with the PDF by hand.

## Test 2: Exact duplicate
- File :Sample_Invoice_001.pdf
- Expected: DO_NOT_PAY
- Result: DO NOT PAY, duplicate message shown, no Approve button.

## Test 3: Wrong total
- File: Sample_Invoice_03_wrong_total.pdf 
- Expected: REVIEW
- Result: Subtotal + tax is 10620.0 but total is 10000.0". I rejected the invoice.

## Test 4: Line items do not match subtotal
- File:  Sample_Invoice_04_bad_lines.pdf 
- Expected: REVIEW
- Result: Line items add up to 9000.0 but subtotal is 8000.0". This was the only problem listed.

## Test 5: Near-duplicate
- File:  Sample_Invoice_05_near_duplicate.pdf 
- Expected: REVIEW, "possible duplicate"
- Result:Possible duplicate: same vendor, total and date as an earlier invoice.It was not marked DO NOT PAY, because the invoice number was different.

## Test 6: Missing invoice number
- File:  Sample_Invoice_06_no_number.pdf
- Expected: REVIEW, "invoice number is missing"
- Result:Invoice number is missing. The tool did not invent a number.

## Test 7: Messy scan
- File:  Sample_Invoice_07_messy_scan.jpg (blurry, tilted, shadowed)
- Expected: fields read correctly, SAFE
- Result:All fields were read correctly despite the blur and tilt. I compared the invoice number, dates, line items and totals with the image.
