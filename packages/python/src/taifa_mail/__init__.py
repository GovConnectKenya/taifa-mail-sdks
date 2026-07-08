"""Taifa Mail SDK for Python.

Email delivery for Kenyan government ministries, counties, and agencies:
send notices, confirmations, and bulletins from your institution's official domain.

    from taifa_mail import TaifaMail

    taifamail = TaifaMail(api_key="tfm_k_your_api_key")
    taifamail.emails.send({
        "from": "hello@yourdomain.com",
        "to": "customer@example.com",
        "subject": "Your receipt",
        "html": "<p>Thanks for your order.</p>",
    })
"""

from .client import TaifaMail
from .errors import TaifaMailError
from .resources.contacts import Contacts
from .resources.domains import Domains
from .resources.emails import Emails
from .resources.mailboxes import Mailboxes
from .resources.suppressions import Suppressions
from .resources.templates import Templates
from .resources.webhooks import Webhooks

__all__ = [
    "TaifaMail",
    "TaifaMailError",
    "Emails",
    "Domains",
    "Mailboxes",
    "Contacts",
    "Suppressions",
    "Templates",
    "Webhooks",
]
__version__ = "0.1.0"
