"""The ``mailboxes`` resource: manage the sending identities available to
the active org. There is no separate "sender address" concept; every send
path (transactional, contacts bulk-send) validates the ``from`` address
against an active mailbox on a verified domain."""

from __future__ import annotations

from typing import Any, Dict, List, Optional

from .._http import HttpTransport
from .._serialize import prune


class Mailboxes:
    """Accessed as ``taifamail.mailboxes``."""

    def __init__(self, http: HttpTransport) -> None:
        self._http = http

    def list(self) -> List[Dict[str, Any]]:
        """List every mailbox registered to the active org, regardless of
        active/verification status."""
        return self._http.request("GET", "/v1/mailboxes/")

    def list_sendable(self) -> List[Dict[str, Any]]:
        """List only mailboxes that can currently be used as a send-from
        identity: active AND on a verified domain. This is the "from"
        picker source for compose/bulk-send flows."""
        return self._http.request("GET", "/v1/mailboxes/sendable")

    def create(
        self,
        email: str,
        domain_id: str,
        display_name: Optional[str] = None,
    ) -> Dict[str, Any]:
        """Register a new mailbox on a domain owned by the org.

        A mailbox only becomes sendable once it is active AND its parent
        domain is verified; see :meth:`list_sendable`.
        """
        body = prune({"email": email, "display_name": display_name, "domain_id": domain_id})
        return self._http.request("POST", "/v1/mailboxes/", body)

    def remove(self, mailbox_id: str) -> None:
        """Remove a mailbox. Fails with 409 if it is referenced by a
        scheduled send or an in-flight broadcast."""
        return self._http.request("DELETE", f"/v1/mailboxes/{mailbox_id}")

    def set_active(self, mailbox_id: str, is_active: bool) -> Dict[str, Any]:
        """Flip a mailbox's active flag.

        Inactive mailboxes drop out of :meth:`list_sendable` and are
        rejected as a send-from address.
        """
        return self._http.request(
            "POST", f"/v1/mailboxes/{mailbox_id}/toggle", {"is_active": is_active}
        )
