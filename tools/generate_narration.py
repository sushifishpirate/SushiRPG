#!/usr/bin/env python3
"""
Sushi RPG - Natural Neural Voice Narration Generator.

Generates the 11 intro voice lines as Minecraft-ready OGG Vorbis files using
high-fidelity neural TTS (edge-tts) and FFmpeg.

Usage:
    python tools/generate_narration.py
    python tools/generate_narration.py --voice en-US-AvaNeural
    python tools/generate_narration.py --voice en-US-EmmaNeural
    python tools/generate_narration.py --voice en-GB-SoniaNeural
"""
import argparse
import asyncio
import os
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

# (file name without extension, exact spoken line)
LINES = [
    ("scene1_void",        "Your life has come to an end."),
    ("scene2_rebirth_a",   "But death was not the end of your story."),
    ("scene2_rebirth_b",   "You have been given another chance."),
    ("scene3_legends_isle", "You have been reincarnated into Legends Isle. A world beyond your former life."),
    ("scene4_journey",     "In this world, your journey begins anew."),
    ("scene4_monsters",    "Fight monsters."),
    ("scene4_experience",  "Earn experience, and grow stronger."),
    ("scene4_gear",        "Discover custom weapons, and powerful armor."),
    ("scene5_legend",      "Your legend has yet to be written."),
    ("scene5_luck",        "Good luck."),
    ("scene5_warning",     "And try not to die."),
]

OUT_DIR = Path("src/main/resources/assets/sushirpg/sounds/narration")

# Clean, warm mastering filter for crisp, natural voice delivery
FFMPEG_FILTER = "highpass=f=60,loudnorm=I=-16:TP=-1.5"


def find_ffmpeg() -> str:
    path = shutil.which("ffmpeg")
    if path:
        return path
    # Check winget standard location on Windows
    local_app_data = os.environ.get("LOCALAPPDATA", "")
    if local_app_data:
        winget_pkgs = Path(local_app_data) / "Microsoft" / "WinGet" / "Packages"
        matches = list(winget_pkgs.glob("**/ffmpeg.exe"))
        if matches:
            return str(matches[0])
    raise FileNotFoundError("ffmpeg not found on PATH or in winget packages.")


async def generate_line(voice: str, rate: str, text: str, mp3_path: Path) -> None:
    import edge_tts
    communicate = edge_tts.Communicate(text, voice, rate=rate)
    await communicate.save(str(mp3_path))


def convert_to_ogg(ffmpeg_bin: str, mp3_path: Path, ogg_path: Path) -> None:
    subprocess.run(
        [
            ffmpeg_bin, "-y", "-loglevel", "error",
            "-i", str(mp3_path),
            "-af", FFMPEG_FILTER,
            "-ac", "1",
            "-ar", "44100",
            "-c:a", "libvorbis",
            "-q:a", "6",
            str(ogg_path)
        ],
        check=True
    )


async def main() -> None:
    parser = argparse.ArgumentParser(description="Generate natural neural narration audio for Sushi RPG")
    parser.add_argument("--voice", default="en-US-AvaNeural",
                        help="Neural voice (e.g. en-US-AvaNeural, en-US-EmmaNeural, en-US-JennyNeural, en-GB-SoniaNeural)")
    parser.add_argument("--rate", default="-6%", help="Speech speed adjustment (e.g. -6%%, -10%%, +0%%)")
    args = parser.parse_args()

    ffmpeg_bin = find_ffmpeg()
    OUT_DIR.mkdir(parents=True, exist_ok=True)

    print(f"Generating narration with voice: {args.voice} (rate: {args.rate})")
    with tempfile.TemporaryDirectory() as tmp_dir:
        tmp_path = Path(tmp_dir)
        for name, text in LINES:
            mp3_file = tmp_path / f"{name}.mp3"
            ogg_file = OUT_DIR / f"{name}.ogg"
            print(f"-> Generating {ogg_file.name}: \"{text}\"")
            await generate_line(args.voice, args.rate, text, mp3_file)
            convert_to_ogg(ffmpeg_bin, mp3_file, ogg_file)

    print("\nAll 11 narration sound files successfully generated!")


if __name__ == "__main__":
    asyncio.run(main())
