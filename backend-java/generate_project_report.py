#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Script pour générer un rapport complet de la structure du projet
Génère: project_structure.txt avec tous les chemins et contenus des fichiers
"""

import os
import sys
from pathlib import Path
from datetime import datetime

# Extensions de fichiers à inclure
INCLUDE_EXTENSIONS = {
    '.java', '.xml', '.properties', '.yaml', '.yml',
    '.dart', '.json', '.md', '.txt', '.sh', '.bat'
}

# Dossiers à ignorer
IGNORE_DIRS = {
    'target', 'build', '.idea', '.vscode', '.git',
    'node_modules', '.gradle', 'bin', 'out',
    '.dart_tool', '.flutter-plugins', '.packages'
}

# Fichiers à ignorer
IGNORE_FILES = {
    '.DS_Store', 'Thumbs.db', '.gitignore',
    '.classpath', '.project', '*.class', '*.jar'
}

def should_include_file(file_path):
    """Vérifie si un fichier doit être inclus dans le rapport"""
    if file_path.name.startswith('.'):
        return False

    if file_path.suffix in INCLUDE_EXTENSIONS:
        return True

    if file_path.name in ['pom.xml', 'pubspec.yaml', 'README.md']:
        return True

    return False

def should_ignore_dir(dir_name):
    """Vérifie si un dossier doit être ignoré"""
    return dir_name in IGNORE_DIRS or dir_name.startswith('.')

def get_file_tree(root_path, prefix=''):
    """Génère l'arborescence des fichiers"""
    tree_lines = []

    try:
        items = sorted(root_path.iterdir(), key=lambda x: (not x.is_dir(), x.name))
    except PermissionError:
        return tree_lines

    for i, item in enumerate(items):
        is_last = (i == len(items) - 1)

        if item.is_dir():
            if should_ignore_dir(item.name):
                continue

            connector = '└── ' if is_last else '├── '
            tree_lines.append(f"{prefix}{connector}{item.name}/")

            extension = '    ' if is_last else '│   '
            tree_lines.extend(get_file_tree(item, prefix + extension))
        else:
            if should_include_file(item):
                connector = '└── ' if is_last else '├── '
                tree_lines.append(f"{prefix}{connector}{item.name}")

    return tree_lines

def read_file_content(file_path):
    """Lit le contenu d'un fichier avec gestion d'erreurs"""
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            return f.read()
    except UnicodeDecodeError:
        try:
            with open(file_path, 'r', encoding='latin-1') as f:
                return f.read()
        except Exception as e:
            return f"[ERREUR: Impossible de lire le fichier - {str(e)}]"
    except Exception as e:
        return f"[ERREUR: {str(e)}]"

def collect_files(root_path, base_path):
    """Collecte tous les fichiers à inclure dans le rapport"""
    files_data = []

    for item in root_path.rglob('*'):
        if item.is_file() and should_include_file(item):
            # Vérifier si le fichier est dans un dossier ignoré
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
    """Génère le rapport complet"""
    output_file = project_root / 'project_structure.txt'

    print(f"🔍 Analyse du projet: {project_root}")
    print(f"📝 Génération du rapport...")

    with open(output_file, 'w', encoding='utf-8') as f:
        # En-tête
        f.write("=" * 80 + "\n")
        f.write("   RAPPORT DE STRUCTURE DU PROJET - SMART DOCUMENT SCANNER\n")
        f.write("=" * 80 + "\n")
        f.write(f"Généré le: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}\n")
        f.write(f"Racine du projet: {project_root}\n")
        f.write("=" * 80 + "\n\n")

        # Section 1: Arborescence
        f.write("📁 ARBORESCENCE DU PROJET\n")
        f.write("=" * 80 + "\n\n")
        f.write(f"{project_root.name}/\n")

        tree_lines = get_file_tree(project_root)
        for line in tree_lines:
            f.write(line + "\n")

        f.write("\n" + "=" * 80 + "\n\n")

        # Section 2: Contenu des fichiers
        f.write("📄 CONTENU DES FICHIERS\n")
        f.write("=" * 80 + "\n\n")

        files_data = collect_files(project_root, project_root)

        if not files_data:
            f.write("⚠️  Aucun fichier trouvé dans le projet.\n\n")
        else:
            for i, file_info in enumerate(files_data, 1):
                # Séparateur
                f.write("\n" + "-" * 80 + "\n")
                f.write(f"📁 Fichier {i}/{len(files_data)}: {file_info['path']}\n")
                f.write("-" * 80 + "\n\n")

                # Contenu
                f.write(file_info['content'])
                f.write("\n\n")

        # Footer
        f.write("=" * 80 + "\n")
        f.write(f"   FIN DU RAPPORT - {len(files_data)} fichiers analysés\n")
        f.write("=" * 80 + "\n")

    print(f"✅ Rapport généré: {output_file}")
    print(f"📊 Nombre de fichiers: {len(files_data)}")
    print(f"💾 Taille du rapport: {output_file.stat().st_size / 1024:.2f} KB")

    return output_file

def main():
    # Déterminer la racine du projet
    if len(sys.argv) > 1:
        project_root = Path(sys.argv[1]).resolve()
    else:
        project_root = Path.cwd()

    if not project_root.exists():
        print(f"❌ Erreur: Le dossier {project_root} n'existe pas!")
        sys.exit(1)

    print("🚀 Générateur de rapport de projet\n")

    try:
        output_file = generate_report(project_root)
        print(f"\n✨ Rapport disponible: {output_file}")
        print("\n💡 Tu peux maintenant partager ce fichier pour analyse!")
    except Exception as e:
        print(f"❌ Erreur lors de la génération: {e}")
        import traceback
        traceback.print_exc()
        sys.exit(1)

if __name__ == '__main__':
    main()