SELECT avg_word_length, text_length, COUNT(*) as count
FROM tbl_product_feature
GROUP BY avg_word_length, text_length
HAVING COUNT(*) > 1;