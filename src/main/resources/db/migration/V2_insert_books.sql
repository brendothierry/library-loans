CREATE INDEX idx_loans_book ON loans(book_id);
CREATE INDEX idx_loans_period ON loans(start_date, finish_date);