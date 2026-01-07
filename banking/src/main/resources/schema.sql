ALTER TABLE bank_account 
ADD CONSTRAINT IF NOT EXISTS chk_account_type 
CHECK (account_type IN ('checking', 'savings'))