from uuid import UUID

import pytest
from app.sharding import shard_for


@pytest.mark.parametrize(
    ("first", "expected"),
    [
        ("0", 0),
        ("3", 0),
        ("4", 1),
        ("7", 1),
        ("8", 2),
        ("b", 2),
        ("c", 3),
        ("f", 3),
    ],
)
def test_shard_for_boundaries(first: str, expected: int) -> None:
    photo_id = UUID(f"{first}0000000-0000-4000-8000-000000000000")
    assert shard_for(photo_id) == expected


def test_shard_uppercase_uuid() -> None:
    photo_id = UUID("C0000000-0000-4000-8000-000000000001")
    assert shard_for(photo_id) == 3
