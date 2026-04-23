package com.tnea.config;

import com.tnea.college.DistrictRepository;
import com.tnea.college.VocationalGroupRepository;
import com.tnea.entity.District;
import com.tnea.entity.VocationalGroup;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds reference data on startup if tables are empty.
 * Idempotent — skips seeding if data already exists.
 *
 * Seeded data:
 *  - All 38 Tamil Nadu districts (English + Tamil names + zone)
 *  - All major TNEA vocational groups
 */
@Slf4j
@Component
public class DataSeeder implements CommandLineRunner {

    private final DistrictRepository districtRepository;
    private final VocationalGroupRepository vocationalGroupRepository;

    public DataSeeder(DistrictRepository districtRepository,
                      VocationalGroupRepository vocationalGroupRepository) {
        this.districtRepository = districtRepository;
        this.vocationalGroupRepository = vocationalGroupRepository;
    }

    @Override
    public void run(String... args) {
        seedDistricts();
        seedVocationalGroups();
    }

    // ── Districts ──────────────────────────────────────────────────────────

    private void seedDistricts() {
        if (districtRepository.count() > 0) {
            log.info("Districts already seeded — skipping ({} records)", districtRepository.count());
            return;
        }

        List<District> districts = List.of(
                District.builder().name("Ariyalur").nameTamil("அரியலூர்").zone("Central").build(),
                District.builder().name("Chengalpattu").nameTamil("செங்கல்பட்டு").zone("North").build(),
                District.builder().name("Chennai").nameTamil("சென்னை").zone("North").build(),
                District.builder().name("Coimbatore").nameTamil("கோயம்புத்தூர்").zone("West").build(),
                District.builder().name("Cuddalore").nameTamil("கடலூர்").zone("North").build(),
                District.builder().name("Dharmapuri").nameTamil("தர்மபுரி").zone("West").build(),
                District.builder().name("Dindigul").nameTamil("திண்டுக்கல்").zone("South").build(),
                District.builder().name("Erode").nameTamil("ஈரோடு").zone("West").build(),
                District.builder().name("Kallakurichi").nameTamil("கள்ளக்குறிச்சி").zone("North").build(),
                District.builder().name("Kancheepuram").nameTamil("காஞ்சிபுரம்").zone("North").build(),
                District.builder().name("Karur").nameTamil("கரூர்").zone("Central").build(),
                District.builder().name("Krishnagiri").nameTamil("கிருஷ்ணகிரி").zone("West").build(),
                District.builder().name("Madurai").nameTamil("மதுரை").zone("South").build(),
                District.builder().name("Mayiladuthurai").nameTamil("மயிலாடுதுறை").zone("Central").build(),
                District.builder().name("Nagapattinam").nameTamil("நாகப்பட்டினம்").zone("Central").build(),
                District.builder().name("Namakkal").nameTamil("நாமக்கல்").zone("West").build(),
                District.builder().name("Nilgiris").nameTamil("நீலகிரி").zone("West").build(),
                District.builder().name("Perambalur").nameTamil("பெரம்பலூர்").zone("Central").build(),
                District.builder().name("Pudukkottai").nameTamil("புதுக்கோட்டை").zone("South").build(),
                District.builder().name("Ramanathapuram").nameTamil("ராமநாதபுரம்").zone("South").build(),
                District.builder().name("Ranipet").nameTamil("ராணிப்பேட்டை").zone("North").build(),
                District.builder().name("Salem").nameTamil("சேலம்").zone("West").build(),
                District.builder().name("Sivaganga").nameTamil("சிவகங்கை").zone("South").build(),
                District.builder().name("Tenkasi").nameTamil("தென்காசி").zone("South").build(),
                District.builder().name("Thanjavur").nameTamil("தஞ்சாவூர்").zone("Central").build(),
                District.builder().name("Theni").nameTamil("தேனி").zone("South").build(),
                District.builder().name("Thoothukudi").nameTamil("தூத்துக்குடி").zone("South").build(),
                District.builder().name("Tiruchirappalli").nameTamil("திருச்சிராப்பள்ளி").zone("Central").build(),
                District.builder().name("Tirunelveli").nameTamil("திருநெல்வேலி").zone("South").build(),
                District.builder().name("Tirupathur").nameTamil("திருப்பத்தூர்").zone("North").build(),
                District.builder().name("Tiruppur").nameTamil("திருப்பூர்").zone("West").build(),
                District.builder().name("Tiruvallur").nameTamil("திருவள்ளூர்").zone("North").build(),
                District.builder().name("Tiruvannamalai").nameTamil("திருவண்ணாமலை").zone("North").build(),
                District.builder().name("Tiruvarur").nameTamil("திருவாரூர்").zone("Central").build(),
                District.builder().name("Vellore").nameTamil("வேலூர்").zone("North").build(),
                District.builder().name("Viluppuram").nameTamil("விழுப்புரம்").zone("North").build(),
                District.builder().name("Virudhunagar").nameTamil("விருதுநகர்").zone("South").build(),
                District.builder().name("Karaikal").nameTamil("காரைக்கால்").zone("Central").build()
        );

        districtRepository.saveAll(districts);
        log.info("Seeded {} Tamil Nadu districts", districts.size());
    }

    // ── Vocational Groups ──────────────────────────────────────────────────

    private void seedVocationalGroups() {
        if (vocationalGroupRepository.count() > 0) {
            log.info("Vocational groups already seeded — skipping ({} records)",
                    vocationalGroupRepository.count());
            return;
        }

        List<VocationalGroup> groups = List.of(
                vg("Agriculture", "AGR", "Agriculture Theory", "Agriculture Practical"),
                vg("Animal Husbandry", "ANH", "Animal Husbandry Theory", "Animal Husbandry Practical"),
                vg("Automobile Engineering", "AUT", "Automobile Theory", "Automobile Practical"),
                vg("Civil Engineering", "CIV", "Civil Theory", "Civil Practical"),
                vg("Commercial Horticulture", "CHO", "Horticulture Theory", "Horticulture Practical"),
                vg("Computer Science", "CSC", "CS Theory", "CS Practical"),
                vg("Electrical Engineering", "ELE", "Electrical Theory", "Electrical Practical"),
                vg("Electronics Engineering", "ECE", "Electronics Theory", "Electronics Practical"),
                vg("Food Processing", "FDP", "Food Processing Theory", "Food Processing Practical"),
                vg("Garment Technology", "GAR", "Garment Theory", "Garment Practical"),
                vg("Home Science", "HOM", "Home Science Theory", "Home Science Practical"),
                vg("Information Technology", "ITC", "IT Theory", "IT Practical"),
                vg("Mechanical Engineering", "MEC", "Mechanical Theory", "Mechanical Practical"),
                vg("Office Management", "OFF", "Office Management Theory", "Office Management Practical"),
                vg("Printing Technology", "PRT", "Printing Theory", "Printing Practical"),
                vg("Textile Technology", "TEX", "Textile Theory", "Textile Practical"),
                vg("Wood Science", "WOD", "Wood Science Theory", "Wood Science Practical"),
                vg("Fisheries", "FSH", "Fisheries Theory", "Fisheries Practical"),
                vg("Mining", "MIN", "Mining Theory", "Mining Practical"),
                vg("Bio-Chemistry", "BCH", "Bio-Chemistry Theory", "Bio-Chemistry Practical"),
                vg("Nursing", "NUR", "Nursing Theory", "Nursing Practical"),
                vg("Pharmacy", "PHR", "Pharmacy Theory", "Pharmacy Practical"),
                vg("Hotel Management", "HOT", "Hotel Management Theory", "Hotel Management Practical"),
                vg("Leather Technology", "LTH", "Leather Theory", "Leather Practical"),
                vg("Rubber Technology", "RUB", "Rubber Theory", "Rubber Practical"),
                vg("Plastic Technology", "PLS", "Plastic Theory", "Plastic Practical"),
                vg("Ceramics Technology", "CER", "Ceramics Theory", "Ceramics Practical"),
                vg("Sugar Technology", "SUG", "Sugar Theory", "Sugar Practical"),
                vg("Chemistry", "CHM", "Chemistry Theory", "Chemistry Practical"),
                vg("Physics", "PHY", "Physics Theory", "Physics Practical"),
                vg("Bio-Technology", "BIO", "Bio-Technology Theory", "Bio-Technology Practical"),
                vg("Environmental Science", "ENV", "Environmental Theory", "Environmental Practical"),
                vg("Remote Sensing", "RMS", "Remote Sensing Theory", "Remote Sensing Practical"),
                vg("Forestry", "FOR", "Forestry Theory", "Forestry Practical"),
                vg("Library Science", "LIB", "Library Science Theory", "Library Science Practical"),
                vg("Shorthand and Typewriting", "SHT", "Shorthand Theory", "Typewriting Practical"),
                vg("Accountancy", "ACC", "Accountancy Theory", "Accountancy Practical"),
                vg("Economics", "ECO", "Economics Theory", "Economics Practical"),
                vg("Co-operation", "COO", "Co-operation Theory", "Co-operation Practical"),
                vg("Statistics", "STA", "Statistics Theory", "Statistics Practical")
        );

        vocationalGroupRepository.saveAll(groups);
        log.info("Seeded {} vocational groups", groups.size());
    }

    private VocationalGroup vg(String name, String code, String s1Name, String s2Name) {
        return VocationalGroup.builder()
                .name(name)
                .code(code)
                .subject1Name(s1Name)
                .subject1Weight(0.5)
                .subject2Name(s2Name)
                .subject2Weight(0.5)
                .build();
    }
}