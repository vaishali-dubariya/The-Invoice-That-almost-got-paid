## The Invoice That Almost Got Paid : Vaishali Dubariya 

## The Problem, in my words
- A city council team receives many supplier invoices as PDFs and scans and types the details in by hand.
This is a slow and mistakes can lead to wrong payments.
I built a web tool where a clerk uploads an invoice,sees the
extracted fileds, and gets a clear status :"Safe to approve" or "Needs human look".

## Questions I asked (and the answers), and questions I'd still ask
- Q1.Which fields matter?
- A: Vendor,invoice number,invoice date,due date,currency,line items,
    subtotal,tax,total

- Q2.What does "safe" mean?
- A: Nothing is missing and all the numbers add up

- Q3.What about the same invoice sent twice?
- A: An exact duplicate must never be approved

- Q4.What if the scan is bad?
- A: The tool must say so and must never guess a value

- Questions I'd still ask:
- Which currencies do suppliers use?(I only allow INR for now)
- Are there approval limits,for example amounts that need a manager?
- Who is allowed to see invocies,and how long should they be stored?

## Assumptions I made
- Invoices are in English and are a PDF or an image format
- All invoices are in INR.Any other currency is sent for review
- Same vendor and same invoice number means an exact duplicate

## What I build and how to run it
- Tech stack: Java 17,Spring Boot,Spring Data JPA,H2 database(file-based),
              HTML+JavaScript frontend,Google Gemini API(gemini-3.5-flash-lite)

- How to run it:
- Requirements: Java 17 and a Gemini API key.
- 1.Clone the repo and go into the folder that contains pom.xml (Invoice).
- 2.Set the key as an environment variable (it is never written in the code):
      Mac/Linux: export GEMINI_API_KEY=your_key_here
      Windows (cmd): set GEMINI_API_KEY=your_key_here
- 3.Start the app: ./mvnw spring-boot:run (Windows: mvnw.cmd spring-boot:run)
- 4.Open http://localhost:8080 and upload an invoice

## How I checked it works
- Before every upload I wrote down what I expected. After the upload I compared every extracted field with 
the original PDF by hand. I ran 7 tests: a clean invoice, an exact duplicate, a wrong total, line items that 
do not match the subtotal, a near-duplicate, a missing invoice number and a messy scan (blurry, tilted, shadowed).

- All 7 gave the result I expected. The tool did not invent a missing invoice number, it kept the near-duplicate 
as REVIEW (not DO_NOT_PAY, because the number was different), and it read the blurry scan correctly.
The full details are in Verification_Log.md.

## How I used AI tools
- Inside the project: Gemini reads the invoice and returns the fields as JSON. It only extracts data. The decision about
  SAFE, REVIEW or DO_NOT_PAY comes from my own Java rules.
- While building: I used Claude to plan the steps, understand errors and review my approach.

## What I'd do next with more time
- Login for clerks 
- Support for other currencies and handwritten or non-English invoices
- Automated unit tests for the validator
- Use a proper database such as PostgreSQL instead of a local H2 file
- Smarter duplicate detection (similar vendor names, small amount changes)
- Rules for approval limits and data retention

## Live Link :https://the-invoice-that-almost-got-paid-en8z.onrender.com


