# -*- coding: utf-8 -*-
"""
Localized Play Store phone screenshots (it, fr).

Re-renders the exact 8 creatives the en-US listing uses (uploaded 2026-09-28),
in the same order, with translated copy. The in-phone app captures are the
same raw shots the English set uses.

Usage:
    cd marketing
    python play_l10n.py            # it + fr
    python play_l10n.py it         # one language

Output: social/<lang>/play_listing/<n>_<name>_<lang>.png
"""
import os
import sys

import studio as S
import studio2 as S2
import social as SO

# Translated copy: key -> lang -> (headline lines, subtitle)
COPY = {
    "desbloquea": {
        "it": (["Sblocca", "tutte e 5 le specie"], "Ogni diploma è un’abitudine più solida."),
        "fr": (["Débloque", "les 5 espèces"], "Chaque diplôme, une habitude plus solide."),
    },
    "crece": {
        "it": (["La tua mascotte cresce", "quando resisti"], "21 giorni. Una nuova specie ti aspetta."),
        "fr": (["Ta mascotte grandit", "quand tu résistes"], "21 jours. Une nouvelle espèce t’attend."),
    },
    "nace": {
        "it": (["Arriva a 21,", "qualcosa si schiude"], "Una specie diversa ogni volta"),
        "fr": (["Atteins 21,", "quelque chose éclot"], "Une espèce différente à chaque fois"),
    },
    "colecciona": {
        "it": (["Colleziona", "5 specie"], "Il tuo autocontrollo, premiato"),
        "fr": (["Collectionne", "5 espèces"], "Ta maîtrise de soi, récompensée"),
    },
    "tiempo": {
        "it": (["Riprenditi il tempo,", "giorno dopo giorno"], "Ogni ricaduta evitata conta"),
        "fr": (["Reprends ton temps,", "jour après jour"], "Chaque rechute évitée compte"),
    },
    "roba": {
        "it": (["Lo scroll ti", "ruba la vita"], "Riprenditi le tue ore"),
        "fr": (["Le scroll te", "vole ta vie"], "Reprends tes heures"),
    },
}

# social.py templates read SO.HOOKS[key][lang]
for k, v in COPY.items():
    SO.HOOKS.setdefault(k, {}).update(v)


def msg(key, accent):
    """studio.py templates read msg[lang] and msg['accent']."""
    return {"accent": accent, **COPY[key]}


def accent_of(key):
    return next(x[1] for x in S2.DECK if x[0] == key)


E = S2.E


def render(lang):
    # Same order as the live en-US listing.
    shots = [
        ("unlock5",        lambda: SO.tpl_mystery("desbloquea", "vert", lang, reveal_one="clasica")),
        ("collect_banner", lambda: S.tpl_banner(E["chispa"], msg("colecciona", accent_of("colecciona")), "display", lang, "dark")),
        ("steals_banner",  lambda: S.tpl_banner(E["brasa"], msg("roba", accent_of("roba")), "display", lang, "color")),
        ("grows_wolf",     lambda: SO.tpl_evolution_row("lobo", "crece", "vert", lang)),
        ("time_banner",    lambda: S.tpl_banner("02_diario", msg("tiempo", accent_of("tiempo")), "display", lang, "color")),
        ("grows_classic",  lambda: SO.tpl_evolution_row("clasica", "crece", "ig_portrait", lang)),
        ("reach21",        lambda: S.tpl_hero(E["lila"], msg("nace", accent_of("nace")), "vert", lang, "color")),
        ("collect_duo",    lambda: S.tpl_duo(E["lila"], E["brasa"], msg("colecciona", accent_of("colecciona")), "vert", lang, "color")),
    ]
    out_dir = os.path.join(SO.SOC, lang, "play_listing")
    os.makedirs(out_dir, exist_ok=True)
    paths = []
    for i, (name, fn) in enumerate(shots, 1):
        p = os.path.join(out_dir, f"{i}_{name}_{lang}.png")
        fn().convert("RGB").save(p, "PNG", optimize=True)
        paths.append(p)
    return paths


if __name__ == "__main__":
    langs = sys.argv[1:] or ["it", "fr"]
    for lang in langs:
        for p in render(lang):
            print(p)
