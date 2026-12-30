ALTER TABLE images
ADD COLUMN product_id UUID REFERENCES product(id) ON DELETE CASCADE;

UPDATE images i
SET product_id = p.id
FROM product p
WHERE p.image_id = i.id;

ALTER TABLE product
    DROP COLUMN image_id;

CREATE INDEX idx_images_product_id ON images(product_id);