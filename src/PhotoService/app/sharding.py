from uuid import UUID


def shard_for(photo_id: UUID) -> int:
    first = str(photo_id)[0]

    if first in "0123":
        return 0
    if first in "4567":
        return 1
    if first in "89ab":
        return 2
    if first in "cdef":
        return 3

    raise ValueError(f"Invalid UUID first character: {first!r}")
