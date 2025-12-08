#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Script pour generer un rapport complet de la structure du projet
Genere: project_files.txt avec tous les chemins ET contenus des fichiers (backend + client)
"""

import os
import sys
from pathlib import Path
from datetime import datetime

# Set UTF-8 encoding for stdout
if sys.platform == 'win32':
    import io
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# Extensions de fichiers a inclure
INCLUDE_EXTENSIONS = {
    '.java', '.xml', '.properties', '.yaml', '.yml',
    '.dart', '.json', '.md', '.txt', '.sh', '.bat',
    '.gradle', '.kts', '.kt', '.swift', '.h', '.m',
    '.html', '.css', '.js', '.ts', '.tsx', '.jsx',
    '.toml', '.cfg', '.ini', '.conf'
}

# Dossiers a ignorer
IGNORE_DIRS = {
    'target', 'build', '.idea', '.vscode', '.git',
    'node_modules', '.gradle', 'bin', 'out',
    '.dart_tool', '.flutter-plugins', '.packages',
    '__pycache__', '.aider.tags.cache.v4', 'generated-sources'
}

# Fichiers a ignorer
IGNORE_FILES = {
    '.DS_Store', 'Thumbs.db', '.gitignore',
    '.classpath', '.project', 'hs_err_pid*.log',
    '.aider.chat.history.md', '.aider.input.history',
    'project_files.txt', 'generate_project_structure.py'
}

def should_include_file(file_path):
    """Verifie si un fichier doit etre inclus dans le rapport"""
    if file_path.name.startswith('.'):
        return False
    
    # Ignorer les fichiers avec des patterns specifiques
    for pattern in IGNORE_FILES:
        if '*' in pattern:
            if file_path.name.startswith(pattern.split('*')[0]):
                return False
        elif file_path.name == pattern:
            return False

    if file_path.suffix.lower() in INCLUDE_EXTENSIONS:
        return True

    if file_path.name in ['pom.xml', 'pubspec.yaml', 'README.md', 'Makefile', 'Dockerfile', 'Podfile']:
        return True

    return False

def should_ignore_dir(dir_name):
    """Verifie si un dossier doit etre ignore"""
    return dir_name in IGNORE_DIRS or dir_name.startswith('.')

def read_file_content(file_path):
    """Lit le contenu d'un fichier avec gestion d'erreurs"""
    # Skip binary files
    binary_extensions = {'.png', '.jpg', '.jpeg', '.gif', '.ico', '.svg', '.webp', '.bmp', '.lock'}
    if file_path.suffix.lower() in binary_extensions:
        return f"[BINARY FILE - {file_path.suffix.upper()} format]"
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            return f.read()
    except UnicodeDecodeError:
        try:
            with open(file_path, 'r', encoding='latin-1') as f:
                return f.read()
        except Exception as e:
            return f"[ERROR: Cannot read file - {str(e)}]"
    except Exception as e:
        return f"[ERROR: {str(e)}]"

def collect_files(root_path, base_path):
    """Collecte tous les fichiers a inclure dans le rapport"""
    files_data = []

    for item in root_path.rglob('*'):
        if item.is_file() and should_include_file(item):
            # Verifier si le fichier est dans un dossier ignore
            if any(should_ignore_dir(part) for part in item.parts):
                continue

            relative_path = item.relative_to(base_path)
            files_data.append({
                'path': str(relative_path),
                'full_path': str(item),
                'content': read_file_content(item)
            })

    return sorted(files_data, key=lambda x: x['path'])

def generate_report(project_root):
    """Genere le rapport complet avec la liste des fichiers et leur contenu"""
    output_file = project_root / 'project_files.txt'

    print(f"[INFO] Analyse du projet: {project_root}")
    print(f"[INFO] Generation du rapport...")

    # Collecter les fichiers du backend
    backend_path = project_root / 'backend-java'
    client_path = project_root / 'client'
    
    backend_files = []
    client_files = []
    root_files = []
    
    # Fichiers a la racine du projet
    for item in project_root.iterdir():
        if item.is_file() and should_include_file(item):
            root_files.append({
                'path': item.name,
                'full_path': str(item),
                'content': read_file_content(item)
            })
    
    # Fichiers du backend
    if backend_path.exists():
        backend_files = collect_files(backend_path, project_root)
    
    # Fichiers du client
    if client_path.exists():
        client_files = collect_files(client_path, project_root)

    all_files = root_files + backend_files + client_files
    total_files = len(all_files)

    with open(output_file, 'w', encoding='utf-8') as f:
        # En-tete
        f.write("=" * 80 + "\n")
        f.write("   PROJECT FILES - SMART DOCUMENT SCANNER\n")
        f.write("=" * 80 + "\n")
        f.write(f"Generated: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}\n")
        f.write(f"Project root: {project_root}\n")
        f.write("=" * 80 + "\n\n")

        # Statistiques
        f.write(f"STATISTICS\n")
        f.write("-" * 40 + "\n")
        f.write(f"   Root files:    {len(root_files)}\n")
        f.write(f"   Backend files: {len(backend_files)}\n")
        f.write(f"   Client files:  {len(client_files)}\n")
        f.write(f"   TOTAL:         {total_files}\n")
        f.write("\n" + "=" * 80 + "\n\n")

        # Section: Fichiers a la racine
        if root_files:
            f.write("=" * 80 + "\n")
            f.write("ROOT FILES\n")
            f.write("=" * 80 + "\n\n")
            for i, file_info in enumerate(root_files, 1):
                f.write("-" * 80 + "\n")
                f.write(f"File: {file_info['path']}\n")
                f.write("-" * 80 + "\n\n")
                f.write(file_info['content'])
                f.write("\n\n")

        # Section: Fichiers Backend
        if backend_files:
            f.write("=" * 80 + "\n")
            f.write("BACKEND (backend-java)\n")
            f.write("=" * 80 + "\n\n")
            for i, file_info in enumerate(backend_files, 1):
                f.write("-" * 80 + "\n")
                f.write(f"File {i}/{len(backend_files)}: {file_info['path']}\n")
                f.write("-" * 80 + "\n\n")
                f.write(file_info['content'])
                f.write("\n\n")

        # Section: Fichiers Client
        if client_files:
            f.write("=" * 80 + "\n")
            f.write("CLIENT (client)\n")
            f.write("=" * 80 + "\n\n")
            for i, file_info in enumerate(client_files, 1):
                f.write("-" * 80 + "\n")
                f.write(f"File {i}/{len(client_files)}: {file_info['path']}\n")
                f.write("-" * 80 + "\n\n")
                f.write(file_info['content'])
                f.write("\n\n")

        # Footer
        f.write("=" * 80 + "\n")
        f.write(f"   END OF REPORT - {total_files} files included\n")
        f.write("=" * 80 + "\n")

    print(f"[OK] Report generated: {output_file}")
    print(f"[STATS] Total files: {total_files}")
    print(f"   - Root: {len(root_files)}")
    print(f"   - Backend: {len(backend_files)}")
    print(f"   - Client: {len(client_files)}")
    print(f"[SIZE] Report size: {output_file.stat().st_size / 1024:.2f} KB")

    return output_file

def main():
    # Determiner la racine du projet
    if len(sys.argv) > 1:
        project_root = Path(sys.argv[1]).resolve()
    else:
        project_root = Path.cwd()

    if not project_root.exists():
        print(f"[ERROR] Folder does not exist: {project_root}")
        sys.exit(1)

    print("Project Files Generator (with content)\n")

    try:
        output_file = generate_report(project_root)
        print(f"\n[DONE] Report available: {output_file}")
        print("\nThis file contains all project files with their FULL CONTENT (backend + client)!")
    except Exception as e:
        print(f"[ERROR] Generation failed: {e}")
        import traceback
        traceback.print_exc()
        sys.exit(1)

if __name__ == '__main__':
    main()