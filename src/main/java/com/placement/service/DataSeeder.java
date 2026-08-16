package com.placement.service;

import com.placement.model.Admin;
import com.placement.model.Application;
import com.placement.model.Company;
import com.placement.model.JobPosting;
import com.placement.model.Student;
import com.placement.repository.AdminRepository;
import com.placement.repository.ApplicationRepository;
import com.placement.repository.CompanyRepository;
import com.placement.repository.JobPostingRepository;
import com.placement.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final CompanyRepository companyRepository;
    private final JobPostingRepository jobPostingRepository;
    private final StudentRepository studentRepository;
    private final ApplicationRepository applicationRepository;
    private final AdminRepository adminRepository;

    @Autowired
    public DataSeeder(CompanyRepository companyRepository,
                      JobPostingRepository jobPostingRepository,
                      StudentRepository studentRepository,
                      ApplicationRepository applicationRepository,
                      AdminRepository adminRepository) {
        this.companyRepository = companyRepository;
        this.jobPostingRepository = jobPostingRepository;
        this.studentRepository = studentRepository;
        this.applicationRepository = applicationRepository;
        this.adminRepository = adminRepository;
    }

    @Override
    public void run(String... args) {
        if (companyRepository.count() == 0) {
            seedAllData();
        } else if (adminRepository.count() == 0) {
            Admin defaultAdmin = new Admin("admin", "admin123", "Placement Cell Admin", "admin@college.edu");
            adminRepository.save(defaultAdmin);
        }
    }

    @Transactional
    public void seedAllData() {
        applicationRepository.deleteAll();
        jobPostingRepository.deleteAll();
        studentRepository.deleteAll();
        companyRepository.deleteAll();
        adminRepository.deleteAll();

        // 0. Seed Admin Account
        Admin defaultAdmin = new Admin("admin", "admin123", "Placement Cell Admin", "admin@college.edu");
        adminRepository.save(defaultAdmin);

        // 1. Seed Companies
        Company google = new Company(
                "Google",
                "Technology & Cloud",
                "https://careers.google.com",
                "campus-hiring@google.com",
                "+1 650-253-0000",
                "Bangalore, India",
                "https://upload.wikimedia.org/wikipedia/commons/2/2f/Google_2015_logo.svg",
                "Google's mission is to organize the world's information and make it universally accessible and useful.",
                "Priya Sharma (University Recruiter)"
        );

        Company microsoft = new Company(
                "Microsoft",
                "Software & AI Services",
                "https://careers.microsoft.com",
                "india-placement@microsoft.com",
                "+1 425-882-8080",
                "Hyderabad, India",
                "https://upload.wikimedia.org/wikipedia/commons/9/96/Microsoft_logo_%282012%29.svg",
                "Microsoft enables digital transformation for the era of an intelligent cloud and an intelligent edge.",
                "Rohan Deshmukh (Lead Talent Acquisition)"
        );

        Company amazon = new Company(
                "Amazon",
                "E-Commerce & AWS Cloud",
                "https://amazon.jobs",
                "campus-india@amazon.com",
                "+1 206-266-1000",
                "Bangalore & Chennai",
                "https://upload.wikimedia.org/wikipedia/commons/a/a9/Amazon_logo.svg",
                "Earth's most customer-centric company, building cloud, e-commerce, and logistics platforms.",
                "Ananya Sen (Campus HR)"
        );

        Company deloitte = new Company(
                "Deloitte USI",
                "Management & Tech Consulting",
                "https://www2.deloitte.com",
                "deloitte-campus@deloitte.com",
                "+91 40 6762 1000",
                "Hyderabad & Mumbai",
                "https://upload.wikimedia.org/wikipedia/commons/5/56/Deloitte.svg",
                "Deloitte provides audit, consulting, financial advisory, risk advisory, and tax services globally.",
                "Vikram Malhotra (Senior Manager Campus)"
        );

        Company infosys = new Company(
                "Infosys",
                "IT Services & Consulting",
                "https://www.infosys.com/careers",
                "freshers@infosys.com",
                "+91 80 2852 0261",
                "Bangalore & Pune",
                "https://upload.wikimedia.org/wikipedia/commons/9/95/Infosys_logo.svg",
                "A global leader in next-generation digital services and enterprise consulting.",
                "Sunita Reddy (Talent Partner)"
        );

        Company tcs = new Company(
                "Tata Consultancy Services (TCS)",
                "IT & Digital Transformation",
                "https://www.tcs.com/careers",
                "campus.tcs@tcs.com",
                "+91 22 6778 9999",
                "Mumbai, Chennai, Pune",
                "https://upload.wikimedia.org/wikipedia/commons/b/b1/Tata_Consultancy_Services_Logo.svg",
                "TCS is an IT services, consulting and business solutions organization that has been partnering with many businesses.",
                "Amitabh Sen (Academic Relationship Manager)"
        );

        List<Company> companies = companyRepository.saveAll(Arrays.asList(google, microsoft, amazon, deloitte, infosys, tcs));

        // 2. Seed Job Postings (Campus Drives)
        JobPosting job1 = new JobPosting(
                google,
                "Software Development Engineer I (SDE-1)",
                "Full-Time",
                "Bangalore",
                28.5,
                "₹28.5 LPA",
                8.0,
                "CSE, IT, ECE",
                "Java, C++, Data Structures, Algorithms, Distributed Systems",
                "Design and develop scalable cloud microservices, optimize high-throughput distributed architectures, and build resilient infrastructure.",
                "Write clean maintainable code, participate in design reviews, collaborate with product teams.",
                "OPEN",
                LocalDate.now().plusDays(15),
                LocalDate.now().plusDays(20),
                8
        );

        JobPosting job2 = new JobPosting(
                microsoft,
                "Cloud Solutions Engineer - Azure",
                "Full-Time",
                "Hyderabad",
                24.0,
                "₹24.0 LPA",
                7.5,
                "CSE, IT, ECE, EEE",
                "Python, C#, Azure, Linux, Networking, Docker, Kubernetes",
                "Work on core Azure services, hybrid cloud integrations, and high-performance serverless computing engines.",
                "Architect cloud migrations, configure infrastructure as code, automate observability pipelines.",
                "OPEN",
                LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(18),
                12
        );

        JobPosting job3 = new JobPosting(
                amazon,
                "SDE Intern (6 Months)",
                "Internship",
                "Bangalore / Chennai",
                12.0,
                "₹12.0 LPA (₹80K/mo Stipend)",
                7.0,
                "CSE, IT",
                "Java, Spring Boot, AWS, SQL, Problem Solving",
                "Build scalable features on Amazon Retail & AWS Platforms during a 6-month hands-on internship with PPO opportunity.",
                "Participate in sprint planning, develop microservices, write unit tests.",
                "OPEN",
                LocalDate.now().plusDays(7),
                LocalDate.now().plusDays(14),
                20
        );

        JobPosting job4 = new JobPosting(
                deloitte,
                "Technology Analyst - Cyber Risk & Analytics",
                "Full-Time",
                "Mumbai / Hyderabad",
                14.5,
                "₹14.5 LPA",
                7.0,
                "CSE, IT, ECE, MECH, CIVIL",
                "SQL, PowerBI, Python, Cyber Security, Risk Frameworks",
                "Provide risk advisory, threat modeling, security architecture assessment, and enterprise analytics to Fortune 500 clients.",
                "Conduct security audits, build reporting dashboards, automate data pipelines.",
                "OPEN",
                LocalDate.now().plusDays(12),
                LocalDate.now().plusDays(22),
                25
        );

        JobPosting job5 = new JobPosting(
                infosys,
                "Specialist Programmer (Power Programmer)",
                "Full-Time",
                "Bangalore / Pune",
                9.5,
                "₹9.5 LPA",
                6.5,
                "CSE, IT, ECE, EEE, MECH",
                "Java, Spring Boot, React, DevOps, CI/CD, MySQL",
                "Develop end-to-end full stack web applications and enterprise platforms for global banking and telecom clients.",
                "Frontend & Backend feature development, API integration, performance optimization.",
                "OPEN",
                LocalDate.now().plusDays(18),
                LocalDate.now().plusDays(25),
                40
        );

        JobPosting job6 = new JobPosting(
                tcs,
                "TCS Digital - System Engineer",
                "Full-Time",
                "Pan India",
                7.5,
                "₹7.5 LPA",
                6.5,
                "CSE, IT, ECE, EEE, MECH, CIVIL",
                "Java, Python, Cloud Fundamentals, REST APIs, DBMS",
                "Transform traditional enterprise systems into modern digital apps leveraging IoT, AI/ML, and cloud services.",
                "Write quality software, test automation, collaborate with agile teams.",
                "CLOSED",
                LocalDate.now().minusDays(5),
                LocalDate.now().minusDays(2),
                50
        );

        List<JobPosting> jobList = jobPostingRepository.saveAll(Arrays.asList(job1, job2, job3, job4, job5, job6));

        // 3. Seed Students
        Student s1 = new Student("2022CSE01", "Aarav Sharma", "aarav.sharma@college.edu", "+91 9876543210", "CSE", 2026, 9.2, "Java, C++, Spring Boot, Docker, Redis", "https://example.com/resume/aarav.pdf", "PLACED", "Google", 28.5, "https://linkedin.com/in/aarav-sharma", "https://github.com/aaravsharma", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150&auto=format&fit=crop&q=80");
        Student s2 = new Student("2022CSE02", "Ananya Verma", "ananya.verma@college.edu", "+91 9876543211", "CSE", 2026, 8.9, "Python, Azure, Kubernetes, Go, FastAPI", "https://example.com/resume/ananya.pdf", "PLACED", "Microsoft", 24.0, "https://linkedin.com/in/ananya-verma", "https://github.com/ananyaverma", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150&auto=format&fit=crop&q=80");
        Student s3 = new Student("2022IT01", "Rohan Patel", "rohan.patel@college.edu", "+91 9876543212", "IT", 2026, 8.4, "React, Node.js, Spring Boot, MySQL, MongoDB", "https://example.com/resume/rohan.pdf", "PLACED", "Deloitte USI", 14.5, "https://linkedin.com/in/rohan-patel", "https://github.com/rohanpatel", "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=150&auto=format&fit=crop&q=80");
        Student s4 = new Student("2022ECE01", "Pooja Hegde", "pooja.hegde@college.edu", "+91 9876543213", "ECE", 2026, 8.1, "C++, Embedded C, Python, IoT, RTOS", "https://example.com/resume/pooja.pdf", "IN_PROCESS", null, null, "https://linkedin.com/in/pooja-hegde", "https://github.com/poojahegde", "https://images.unsplash.com/photo-1580489944761-15a19d654956?w=150&auto=format&fit=crop&q=80");
        Student s5 = new Student("2022CSE03", "Karthik Raja", "karthik.raja@college.edu", "+91 9876543214", "CSE", 2026, 7.8, "Java, Spring Boot, AWS, Angular, SQL", "https://example.com/resume/karthik.pdf", "IN_PROCESS", null, null, "https://linkedin.com/in/karthik-raja", "https://github.com/karthikraja", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150&auto=format&fit=crop&q=80");
        Student s6 = new Student("2022IT02", "Sneha Nair", "sneha.nair@college.edu", "+91 9876543215", "IT", 2026, 8.7, "Data Science, Machine Learning, Python, PyTorch, SQL", "https://example.com/resume/sneha.pdf", "PLACED", "Amazon", 12.0, "https://linkedin.com/in/sneha-nair", "https://github.com/snehanair", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150&auto=format&fit=crop&q=80");
        Student s7 = new Student("2022EEE01", "Vikram Rathore", "vikram.rathore@college.edu", "+91 9876543216", "EEE", 2026, 7.4, "PLC, MATLAB, C++, Python, Power Systems", "https://example.com/resume/vikram.pdf", "UNPLACED", null, null, "https://linkedin.com/in/vikram-rathore", "https://github.com/vikramrathore", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150&auto=format&fit=crop&q=80");
        Student s8 = new Student("2022MECH01", "Divya Menon", "divya.menon@college.edu", "+91 9876543217", "MECH", 2026, 7.6, "AutoCAD, SolidWorks, Python, Data Analytics, ANSYS", "https://example.com/resume/divya.pdf", "PLACED", "Infosys", 9.5, "https://linkedin.com/in/divya-menon", "https://github.com/divyamenon", "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=150&auto=format&fit=crop&q=80");
        Student s9 = new Student("2022CSE04", "Manish Kumar", "manish.kumar@college.edu", "+91 9876543218", "CSE", 2026, 8.0, "JavaScript, React, Node.js, Express, PostgreSQL", "https://example.com/resume/manish.pdf", "IN_PROCESS", null, null, "https://linkedin.com/in/manish-kumar", "https://github.com/manishkumar", "https://images.unsplash.com/photo-1522075469751-3a6694fb2f61?w=150&auto=format&fit=crop&q=80");
        Student s10 = new Student("2022ECE02", "Meera Iyer", "meera.iyer@college.edu", "+91 9876543219", "ECE", 2026, 8.3, "VLSI, Verilog, Digital Signal Processing, Python", "https://example.com/resume/meera.pdf", "IN_PROCESS", null, null, "https://linkedin.com/in/meera-iyer", "https://github.com/meeraiyer", "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=150&auto=format&fit=crop&q=80");
        Student s11 = new Student("2022IT03", "Harish Natarajan", "harish.n@college.edu", "+91 9876543220", "IT", 2026, 8.8, "Java, Spring Boot, Microservices, Hibernate, AWS", "https://example.com/resume/harish.pdf", "PLACED", "Tata Consultancy Services (TCS)", 7.5, "https://linkedin.com/in/harish-natarajan", "https://github.com/harishnatarajan", "https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?w=150&auto=format&fit=crop&q=80");
        Student s12 = new Student("2022CIVIL01", "Sanjay Dutt", "sanjay.d@college.edu", "+91 9876543221", "CIVIL", 2026, 6.9, "STAAD Pro, Revit, MS Excel, Surveying, Project Management", "https://example.com/resume/sanjay.pdf", "UNPLACED", null, null, "https://linkedin.com/in/sanjay-dutt", "https://github.com/sanjaydutt", "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=150&auto=format&fit=crop&q=80");

        List<Student> students = studentRepository.saveAll(Arrays.asList(s1, s2, s3, s4, s5, s6, s7, s8, s9, s10, s11, s12));

        // 4. Seed Applications & Recruitment Pipeline
        Application app1 = new Application(job1, s1, LocalDate.now().minusDays(10), "SELECTED", "Offer Released", "Outstanding algorithmic problem solving and system design capability.", 28.5);
        Application app2 = new Application(job2, s2, LocalDate.now().minusDays(8), "SELECTED", "Offer Released", "Strong Azure cloud architecture and container orchestration skills.", 24.0);
        Application app3 = new Application(job4, s3, LocalDate.now().minusDays(12), "SELECTED", "Offer Released", "Excellent analytical thinking and clear communication.", 14.5);
        Application app4 = new Application(job3, s6, LocalDate.now().minusDays(6), "SELECTED", "PPO Offered", "Exceptional data modeling and fast prototyping during hackathon.", 12.0);
        Application app5 = new Application(job5, s8, LocalDate.now().minusDays(14), "SELECTED", "Offer Released", "Solid core Java and eagerness to learn full-stack stack.", 9.5);
        Application app6 = new Application(job6, s11, LocalDate.now().minusDays(20), "SELECTED", "Offer Released", "Clear communication and strong web programming foundation.", 7.5);

        // In-progress applications
        Application app7 = new Application(job1, s2, LocalDate.now().minusDays(4), "TECHNICAL_INTERVIEW", "Round 2 Technical", "Cleared online assessment with 100% score.", null);
        Application app8 = new Application(job2, s4, LocalDate.now().minusDays(3), "TECHNICAL_INTERVIEW", "System Design Round", "Very good knowledge in networking and Linux internals.", null);
        Application app9 = new Application(job3, s5, LocalDate.now().minusDays(5), "ONLINE_ASSESSMENT", "Coding Test Scheduled", "Profile shortlisted based on CGPA and portfolio.", null);
        Application app10 = new Application(job4, s9, LocalDate.now().minusDays(2), "HR_INTERVIEW", "Final Cultural Fit", "Passed Tech rounds with positive feedback.", null);
        Application app11 = new Application(job5, s10, LocalDate.now().minusDays(4), "SHORTLISTED", "Resume Screening Complete", "Eligible for online test.", null);
        Application app12 = new Application(job1, s5, LocalDate.now().minusDays(7), "REJECTED", "Assessment Round", "Could not clear dynamic programming section.", null);
        Application app13 = new Application(job2, s7, LocalDate.now().minusDays(6), "APPLIED", "Application Submitted", "Pending initial CGPA review.", null);

        applicationRepository.saveAll(Arrays.asList(app1, app2, app3, app4, app5, app6, app7, app8, app9, app10, app11, app12, app13));
    }
}
