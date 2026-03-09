#!/bin/bash
# Downloads public domain artwork from Wikimedia Commons for use as sample images.
# All selected works are in the public domain (pre-1900, no copyright restrictions).
#
# Run this script from the project root:
#   chmod +x scripts/download_sample_art.sh && ./scripts/download_sample_art.sh
#
# After running, place the downloaded .jpg files into:
#   app/src/main/res/drawable-nodpi/
# and update the BundledArtworkRepository to reference them.

OUTPUT_DIR="app/src/main/assets/artworks"
mkdir -p "$OUTPUT_DIR"

echo "Downloading public domain artworks..."

# Starry Night - Vincent van Gogh (1889)
curl -L -o "$OUTPUT_DIR/starry_night.jpg" \
  "https://upload.wikimedia.org/wikipedia/commons/thumb/e/ea/Van_Gogh_-_Starry_Night_-_Google_Art_Project.jpg/1280px-Van_Gogh_-_Starry_Night_-_Google_Art_Project.jpg"

# Girl with a Pearl Earring - Johannes Vermeer (1665)
curl -L -o "$OUTPUT_DIR/pearl_earring.jpg" \
  "https://upload.wikimedia.org/wikipedia/commons/thumb/0/0f/1665_Girl_with_a_Pearl_Earring.jpg/800px-1665_Girl_with_a_Pearl_Earring.jpg"

# The Great Wave off Kanagawa - Hokusai (1831)
curl -L -o "$OUTPUT_DIR/great_wave.jpg" \
  "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a5/Tsunami_by_hokusai_19th_century.jpg/1280px-Tsunami_by_hokusai_19th_century.jpg"

# Water Lilies - Claude Monet (1906)
curl -L -o "$OUTPUT_DIR/water_lilies.jpg" \
  "https://upload.wikimedia.org/wikipedia/commons/thumb/a/aa/Claude_Monet_-_Water_Lilies_-_1906%2C_Ryerson.jpg/1280px-Claude_Monet_-_Water_Lilies_-_1906%2C_Ryerson.jpg"

# The Birth of Venus - Sandro Botticelli (1485)
curl -L -o "$OUTPUT_DIR/birth_of_venus.jpg" \
  "https://upload.wikimedia.org/wikipedia/commons/thumb/0/0b/Sandro_Botticelli_-_La_nascita_di_Venere_-_Google_Art_Project_-_edited.jpg/1280px-Sandro_Botticelli_-_La_nascita_di_Venere_-_Google_Art_Project_-_edited.jpg"

# A Sunday on La Grande Jatte - Georges Seurat (1886)
curl -L -o "$OUTPUT_DIR/grande_jatte.jpg" \
  "https://upload.wikimedia.org/wikipedia/commons/thumb/7/7d/A_Sunday_on_La_Grande_Jatte%2C_Georges_Seurat%2C_1884.jpg/1280px-A_Sunday_on_La_Grande_Jatte%2C_Georges_Seurat%2C_1884.jpg"

echo ""
echo "Done! Downloaded $(ls -1 "$OUTPUT_DIR"/*.jpg 2>/dev/null | wc -l) artworks to $OUTPUT_DIR"
echo ""
echo "To use these in the app, update BundledArtworkRepository to use AssetSource"
echo "or copy them to app/src/main/res/drawable-nodpi/ (rename to valid resource names)."
