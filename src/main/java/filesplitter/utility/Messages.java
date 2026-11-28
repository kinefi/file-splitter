/*
 * DosyaParcalayici (FileSplitter)
 *
 * Copyright (C) 2006-2026 T. E. KALAYCI
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package filesplitter.utility;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

public final class Messages {
    public static final String TR = "tr";
    public static final String EN = "en";

    // UI Keys
    public static final String MAIN_FRAME_TITLE = "AnaPencere.Baslik";
    public static final String SIZE_TAG = "AnaPencere.ParcaBoyutuEtiket";
    public static final String SIZE_INFO = "AnaPencere.DosyaBoyutuEtiket";
    public static final String SELECT_FILE = "AnaPencere.DosyaSecEtiket";
    public static final String SELECT_FILE_TOOLTIP = "AnaPencere.DosyaSecTooltip";
    public static final String SPLIT_TOOLTIP = "AnaPencere.ParcalaTooltip";
    public static final String SPLIT = "AnaPencere.ParcalaEtiket";
    public static final String SIZE_WARNING = "AnaPencere.BoyutSiniriUyari";
    public static final String INVALID_SIZE_WARNING = "AnaPencere.GecersizBoyutUyari";
    public static final String NO_FILE_SELECTED = "AnaPencere.DosyaSecilmediUyari";
    public static final String JOIN = "AnaPencere.BirlestirEtiket";
    public static final String JOIN_TOOLTIP = "AnaPencere.BirlestirTooltip";
    public static final String EXIT = "AnaPencere.Cikis";
    public static final String CLEAR = "AnaPencere.Temizle";
    public static final String LICENSE = "AnaPencere.Lisans";
    public static final String ABOUT = "AnaPencere.Hakkinda";
    public static final String FILE = "AnaPencere.Dosya";
    public static final String ENGLISH = "AnaPencere.Ingilizce";
    public static final String TURKISH = "AnaPencere.Turkce";
    public static final String LANGUAGE = "AnaPencere.Dil";
    public static final String COMPLETE = "AnaPencere.IslemTamamlandi";
    public static final String STARTED = "AnaPencere.IslemBasladi";
    public static final String DRAG_DROP_HINT = "AnaPencere.SurukleBirakIpucu";

    // Operation Keys
    public static final String SELECT = "DosyaParcalayici.Sec";
    public static final String JOINING = "DosyaParcalayici.Birlestirme";
    public static final String OVERWRITE = "DosyaParcalayici.UstuneYazmaSorgu";
    public static final String SPLITTING = "DosyaParcalayici.Parcalama";
    public static final String ERROR = "DosyaParcalayici.HataMesaj";
    public static final String CREATING = "DosyaParcalayici.DosyaYaratiliyor";
    public static final String FILE_COUNT = "DosyaParcalayici.DosyaAdediMesaj";
    public static final String FILE_SIZE = "DosyaParcalayici.DosyaBoyutMesaj";
    public static final String LIMIT_ERROR = "DosyaParcalayici.SinirHata";
    public static final String PART_ERROR = "DosyaParcalayici.ParcaDosyaHata";
    public static final String FILE_ADDING = "DosyaParcalayici.DosyaEkleniyor";
    public static final String CHECKSUM_CREATED = "DosyaParcalayici.ChecksumCreated";
    public static final String CHECKSUM_ERROR = "DosyaParcalayici.ChecksumError";
    public static final String CHECKSUM_OK = "DosyaParcalayici.ChecksumOK";
    public static final String CHECKSUM_MISSING = "DosyaParcalayici.ChecksumMissing";
    public static final String FILE_EXISTS_ERROR = "DosyaParcalayici.FileExists";
    public static final String DELETE_PARTS_PROMPT = "DosyaParcalayici.ParcalariSilSorgu";
    public static final String DELETED_FILE = "DosyaParcalayici.DosyaSilindi";

    private static String currentLanguage = EN;
    private static ResourceBundle resourceBundle;

    static {
        initialize(EN);
    }

    private Messages() {
    }

    public static synchronized void initialize(String language) {
        currentLanguage = (TR.equalsIgnoreCase(language)) ? TR : EN;
        resourceBundle = ResourceBundle.getBundle("messages", Locale.forLanguageTag(currentLanguage));
    }

    public static String getLanguage() {
        return currentLanguage;
    }

    public static String getString(String key) {
        try {
            return resourceBundle.getString(key);
        } catch (MissingResourceException e) {
            return '!' + key + '!';
        }
    }

    public static String getFormattedString(String key, Object... args) {
        return MessageFormat.format(getString(key), args);
    }
}
