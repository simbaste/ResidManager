-- V34__Add_Payslip_Urls_To_Guarantors.sql
ALTER TABLE guarantors ADD COLUMN IF NOT EXISTS payslip_urls TEXT;
