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

    def list_mine(self) -> List[Dict[str, Any]]:
        """List the mailboxes assigned to the authenticated user."""
        return self._http.request("GET", "/v1/mailboxes/mine")

    def get(self, mailbox_id: str) -> Dict[str, Any]:
        """Fetch a single mailbox by id."""
        return self._http.request("GET", f"/v1/mailboxes/{mailbox_id}")

    def create(
        self,
        local_part: str,
        domain_id: str,
        display_name: Optional[str] = None,
        quota_bytes: Optional[int] = None,
        type: str = "person",
    ) -> Dict[str, Any]:
        """Register a new mailbox on a domain owned by the org.

        ``local_part`` is the part before the ``@`` (max 64 chars); the full
        ``address`` is derived from it and the domain. Creating a mailbox
        consumes the org's ICTA-approved allocation - an org cannot exceed its
        approved mailbox count. Returns ``{ mailbox, app_password,
        client_settings }`` (the app password is shown only once). A mailbox
        only becomes sendable once it is active AND its parent domain is
        verified; see :meth:`list_sendable`.
        """
        body = prune({
            "local_part": local_part,
            "domain_id": domain_id,
            "display_name": display_name,
            "quota_bytes": quota_bytes,
            "type": type,
        })
        return self._http.request("POST", "/v1/mailboxes/", body)

    def update(
        self,
        mailbox_id: str,
        display_name: Optional[str] = None,
        quota_bytes: Optional[int] = None,
    ) -> Dict[str, Any]:
        """Update a mailbox's display name and/or quota."""
        body = prune({"display_name": display_name, "quota_bytes": quota_bytes})
        return self._http.request("PATCH", f"/v1/mailboxes/{mailbox_id}", body)

    def activate(self, mailbox_id: str) -> Dict[str, Any]:
        """Reactivate a suspended mailbox so it can send again and reappears
        in :meth:`list_sendable`."""
        return self._http.request("POST", f"/v1/mailboxes/{mailbox_id}/activate")

    def suspend(self, mailbox_id: str) -> Dict[str, Any]:
        """Suspend a mailbox. It drops out of :meth:`list_sendable` and is
        rejected as a send-from address (422)."""
        return self._http.request("POST", f"/v1/mailboxes/{mailbox_id}/suspend")

    def remove(self, mailbox_id: str) -> None:
        """Delete a mailbox. Fails with 409 if it is referenced by a
        scheduled send or an in-flight broadcast."""
        return self._http.request("DELETE", f"/v1/mailboxes/{mailbox_id}")
