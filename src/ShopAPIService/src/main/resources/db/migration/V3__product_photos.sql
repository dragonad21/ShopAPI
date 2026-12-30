CREATE TABLE product_photos (
    product_id UUID NOT NULL REFERENCES product(id) ON DELETE CASCADE,
    photo_id UUID NOT NULL,
    PRIMARY KEY (product_id, photo_id)
);

DROP TABLE IF EXISTS images;