
/* =========================================
   D.S.GROUP EDUCATION
   FINAL JavaScript - script.js
========================================= */


/* 1. COMMON HELPERS */

const API_BASE = "https://dsgroup-backend.onrender.com";
const STUDENT_API = `${API_BASE}/api/students`;

async function readResponse(response) {
    try {
        return await response.json();
    } catch {
        return {};
    }
}

function setMessage(element, message, color = "#153761") {
    if (element) {
        element.textContent = message;
        element.style.color = color;
    }
}

function setText(id, value, fallback = "-") {
    const element = document.getElementById(id);

    if (element) {
        element.textContent =
            value !== null && value !== undefined && value !== ""
                ? value
                : fallback;
    }
}


/* 2. CURRENT YEAR */

const currentYear = document.getElementById("currentYear");

if (currentYear) {
    currentYear.textContent = new Date().getFullYear();
}


/* 3. MOBILE MENU */

const menuToggle = document.getElementById("menuToggle");
const navbar = document.getElementById("navbar");

if (menuToggle && navbar) {

    menuToggle.addEventListener("click", function () {

        navbar.classList.toggle("active");

        const isOpen = navbar.classList.contains("active");

        menuToggle.textContent = isOpen ? "✕" : "☰";
        menuToggle.setAttribute(
            "aria-label",
            isOpen ? "Close menu" : "Open menu"
        );

    });

    navbar.querySelectorAll("a").forEach(function (link) {

        link.addEventListener("click", function () {

            navbar.classList.remove("active");
            menuToggle.textContent = "☰";
            menuToggle.setAttribute("aria-label", "Open menu");

        });

    });

}


/* 4. COURSE CATEGORY FILTER */

const filterButtons = document.querySelectorAll(".filter-btn");
const courseCards = document.querySelectorAll(".course-card");

filterButtons.forEach(function (button) {

    button.addEventListener("click", function () {

        filterButtons.forEach(function (btn) {
            btn.classList.remove("active");
        });

        button.classList.add("active");

        const selectedCategory = button.getAttribute("data-filter");

        courseCards.forEach(function (card) {

            const cardCategory = card.getAttribute("data-category");

            card.style.display =
                selectedCategory === "all" ||
                selectedCategory === cardCategory
                    ? ""
                    : "none";

        });

    });

});


/* 5. ADMISSION ENQUIRY FORM */

const admissionForm = document.getElementById("admissionForm");
const formMessage = document.getElementById("formMessage");

if (admissionForm) {

    admissionForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const studentName =
            document.getElementById("studentName").value.trim();

        const fatherName =
            document.getElementById("fatherName").value.trim();

        const mobile =
            document.getElementById("mobile").value.trim();

        const whatsapp =
            document.getElementById("whatsapp").value.trim();

        const email =
            document.getElementById("email").value.trim();

        const qualification =
            document.getElementById("qualification").value.trim();

        const course =
            document.getElementById("interestedCourse").value;

        const mode =
            document.getElementById("studyMode").value;

        const address =
            document.getElementById("address").value.trim();

        const message =
            document.getElementById("message").value.trim();


        if (!/^[0-9]{10}$/.test(mobile)) {
            setMessage(
                formMessage,
                "Please enter a valid 10-digit mobile number.",
                "red"
            );
            return;
        }

        if (whatsapp !== "" && !/^[0-9]{10}$/.test(whatsapp)) {
            setMessage(
                formMessage,
                "Please enter a valid 10-digit WhatsApp number.",
                "red"
            );
            return;
        }


        const enquiry = {
            studentName,
            fatherName,
            mobileNumber: mobile,
            whatsapp,
            email,
            qualification,
            course,
            mode,
            address,
            message
        };


        const submitButton =
            admissionForm.querySelector('button[type="submit"]');

        try {

            if (submitButton) submitButton.disabled = true;

            setMessage(
                formMessage,
                "Submitting your enquiry..."
            );

            const response = await fetch(
                `${API_BASE}/api/enquiries`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify(enquiry)
                }
            );

            const data = await readResponse(response);

            if (!response.ok) {
                throw new Error(
                    data.message || "Unable to save your enquiry."
                );
            }

            setMessage(
                formMessage,
                `Thank you, ${studentName}! Your enquiry has been submitted successfully.`,
                "green"
            );

            admissionForm.reset();

        } catch (error) {

            setMessage(
                formMessage,
                "Unable to submit enquiry. Please check your connection and try again.",
                "red"
            );

            console.error("Enquiry saving error:", error);

        } finally {

            if (submitButton) submitButton.disabled = false;

        }

    });

}


/* 6. WHATSAPP BUTTON */

// Add official institute WhatsApp number here later.
// Format: country code + 10-digit mobile number.
// Example format: 91XXXXXXXXXX

const INSTITUTE_WHATSAPP_NUMBER = "917440504074";

const whatsappButton =
    document.getElementById("whatsappButton");

if (whatsappButton) {

    whatsappButton.addEventListener("click", function (event) {

        event.preventDefault();

        if (!/^[0-9]{12}$/.test(INSTITUTE_WHATSAPP_NUMBER)) {

            alert(
                "Official WhatsApp number is not configured yet."
            );

            return;
        }

        const whatsappMessage =
            "Hello D.S.GROUP EDUCATION, I want information about courses and admissions.";

        const whatsappURL =
            "https://wa.me/" +
            INSTITUTE_WHATSAPP_NUMBER +
            "?text=" +
            encodeURIComponent(whatsappMessage);

        window.open(
            whatsappURL,
            "_blank",
            "noopener,noreferrer"
        );

    });

}


/* =========================================
   7. STUDENT LOGIN
========================================= */

const studentLoginForm =
    document.getElementById("studentLoginForm");

const studentLoginMessage =
    document.getElementById("studentLoginMessage");

const studentLoginSection =
    document.getElementById("studentLoginSection");

const studentPasswordSection =
    document.getElementById("studentPasswordSection");

const studentDashboardSection =
    document.getElementById("studentDashboardSection");

const studentPasswordMessage =
    document.getElementById("studentPasswordMessage");


if (studentPasswordSection) {
    studentPasswordSection.hidden = true;
}

if (studentDashboardSection) {
    studentDashboardSection.hidden = true;
}


if (studentLoginForm) {

    studentLoginForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const studentId =
            document.getElementById("studentId").value.trim();

        const password =
            document.getElementById("studentPassword").value;

        const loginButton =
            document.getElementById("studentLoginButton");

        try {

            if (loginButton) loginButton.disabled = true;

            setMessage(
                studentLoginMessage,
                "Logging in..."
            );

            const response = await fetch(
                `${STUDENT_API}/login`,
                {
                    method: "POST",
                    credentials: "include",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        studentId,
                        password
                    })
                }
            );

            const data = await readResponse(response);

            if (!response.ok) {
                throw new Error(
                    data.message || "Invalid Student ID or Password."
                );
            }

            studentLoginSection.hidden = true;

            if (data.mustChangePassword === true) {

                studentPasswordSection.hidden = false;
                studentDashboardSection.hidden = true;

                document.getElementById(
                    "currentStudentPassword"
                ).value = password;

                setMessage(
                    studentPasswordMessage,
                    "Please create a new password to continue."
                );

                return;
            }

            await loadStudentDashboard();

        } catch (error) {

            setMessage(
                studentLoginMessage,
                error.message,
                "red"
            );

        } finally {

            if (loginButton) loginButton.disabled = false;

        }

    });

}


/* =========================================
   8. LOAD STUDENT DASHBOARD
========================================= */

async function loadStudentDashboard() {

    try {

        const profileResponse = await fetch(
            `${STUDENT_API}/profile`,
            {
                method: "GET",
                credentials: "include"
            }
        );

        const profile = await readResponse(profileResponse);

        if (!profileResponse.ok) {
            throw new Error(
                profile.message || "Unable to load student profile."
            );
        }


        const enquiryResponse = await fetch(
            `${STUDENT_API}/my-enquiry`,
            {
                method: "GET",
                credentials: "include"
            }
        );

        const enquiry = await readResponse(enquiryResponse);

        if (!enquiryResponse.ok) {
            throw new Error(
                enquiry.message || "Unable to load admission enquiry."
            );
        }


        // STUDENT NAME

        setText(
            "dashboardStudentName",
            profile.studentName,
            "Student"
        );


        // STUDENT PROFILE

        setText("profileStudentId", profile.studentId);
        setText("profileStudentName", profile.studentName);
        setText("profileFatherName", profile.fatherName);

        setText(
            "profileMobile",
            profile.mobileNumber || profile.mobile
        );

        setText("profileWhatsapp", profile.whatsapp);
        setText("profileEmail", profile.email);
        setText("profileQualification", profile.qualification);
        setText("profileAddress", profile.address);


        // STUDENT ADMISSION ENQUIRY

        setText("myEnquiryId", enquiry.enquiryId);
        setText("myEnquiryCourse", enquiry.course);
        setText("myEnquiryMode", enquiry.mode);
        setText("myEnquiryMessage", enquiry.message);


        // ADMISSION STATUS

        const rawStatus = String(
            enquiry.admissionStatus || "PENDING"
        ).trim().toUpperCase();

        const statusLabels = {
            PENDING: "Pending",
            UNDER_REVIEW: "Under Review",
            APPROVED: "Approved",
            REJECTED: "Rejected"
        };

        const readableStatus =
            statusLabels[rawStatus] || "Pending";

        setText(
            "studentAdmissionStatus",
            readableStatus
        );


        // SHOW DASHBOARD

        if (studentLoginSection) {
            studentLoginSection.hidden = true;
        }

        if (studentPasswordSection) {
            studentPasswordSection.hidden = true;
        }

        if (studentDashboardSection) {
            studentDashboardSection.hidden = false;
        }

    } catch (error) {

        console.error(
            "Student dashboard error:",
            error
        );

        alert(
            error.message ||
            "Unable to load your dashboard. Please login again."
        );

        if (studentDashboardSection) {
            studentDashboardSection.hidden = true;
        }

        if (studentLoginSection) {
            studentLoginSection.hidden = false;
        }

    }

}


/* =========================================
   9. FIRST LOGIN PASSWORD CHANGE
========================================= */

const studentChangePasswordForm =
    document.getElementById("studentChangePasswordForm");

if (studentChangePasswordForm) {

    studentChangePasswordForm.addEventListener(
        "submit",
        async function (event) {

            event.preventDefault();

            const currentPassword =
                document.getElementById(
                    "currentStudentPassword"
                ).value;

            const newPassword =
                document.getElementById(
                    "newStudentPassword"
                ).value;

            const confirmPassword =
                document.getElementById(
                    "confirmStudentPassword"
                ).value;

            const submitButton =
                studentChangePasswordForm.querySelector(
                    'button[type="submit"]'
                );


            if (newPassword.length < 8) {

                setMessage(
                    studentPasswordMessage,
                    "New password must contain at least 8 characters.",
                    "red"
                );

                return;
            }

            if (newPassword !== confirmPassword) {

                setMessage(
                    studentPasswordMessage,
                    "New password and confirm password do not match.",
                    "red"
                );

                return;
            }

            if (newPassword === currentPassword) {

                setMessage(
                    studentPasswordMessage,
                    "New password must be different from the current password.",
                    "red"
                );

                return;
            }


            try {

                if (submitButton) submitButton.disabled = true;

                setMessage(
                    studentPasswordMessage,
                    "Updating password..."
                );

                const response = await fetch(
                    `${STUDENT_API}/change-password`,
                    {
                        method: "POST",
                        credentials: "include",
                        headers: {
                            "Content-Type": "application/json"
                        },
                        body: JSON.stringify({
                            currentPassword,
                            newPassword
                        })
                    }
                );

                const data = await readResponse(response);

                if (!response.ok) {
                    throw new Error(
                        data.message || "Password update failed."
                    );
                }

                studentChangePasswordForm.reset();

                setMessage(
                    studentPasswordMessage,
                    "Password changed successfully! Loading dashboard...",
                    "green"
                );

                await loadStudentDashboard();

            } catch (error) {

                setMessage(
                    studentPasswordMessage,
                    error.message,
                    "red"
                );

            } finally {

                if (submitButton) submitButton.disabled = false;

            }

        }
    );

}


/* =========================================
   10. DASHBOARD PASSWORD CHANGE
========================================= */

const openStudentPasswordForm =
    document.getElementById("openStudentPasswordForm");

const studentDashboardPasswordForm =
    document.getElementById("studentDashboardPasswordForm");


if (studentDashboardPasswordForm) {
    studentDashboardPasswordForm.hidden = true;
}


if (openStudentPasswordForm && studentDashboardPasswordForm) {

    openStudentPasswordForm.addEventListener("click", function () {

        studentDashboardPasswordForm.hidden =
            !studentDashboardPasswordForm.hidden;

    });

}


if (studentDashboardPasswordForm) {

    studentDashboardPasswordForm.addEventListener(
        "submit",
        async function (event) {

            event.preventDefault();

            const currentPassword =
                document.getElementById(
                    "dashboardCurrentPassword"
                ).value;

            const newPassword =
                document.getElementById(
                    "dashboardNewPassword"
                ).value;

            const confirmPassword =
                document.getElementById(
                    "dashboardConfirmPassword"
                ).value;

            const message =
                document.getElementById(
                    "dashboardPasswordMessage"
                );

            const submitButton =
                studentDashboardPasswordForm.querySelector(
                    'button[type="submit"]'
                );


            if (newPassword.length < 8) {

                setMessage(
                    message,
                    "New password must contain at least 8 characters.",
                    "red"
                );

                return;
            }

            if (newPassword !== confirmPassword) {

                setMessage(
                    message,
                    "New password and confirm password do not match.",
                    "red"
                );

                return;
            }

            if (newPassword === currentPassword) {

                setMessage(
                    message,
                    "New password must be different from the current password.",
                    "red"
                );

                return;
            }


            try {

                if (submitButton) submitButton.disabled = true;

                setMessage(
                    message,
                    "Updating password..."
                );

                const response = await fetch(
                    `${STUDENT_API}/change-password`,
                    {
                        method: "POST",
                        credentials: "include",
                        headers: {
                            "Content-Type": "application/json"
                        },
                        body: JSON.stringify({
                            currentPassword,
                            newPassword
                        })
                    }
                );

                const data = await readResponse(response);

                if (!response.ok) {
                    throw new Error(
                        data.message || "Password update failed."
                    );
                }

                studentDashboardPasswordForm.reset();

                setMessage(
                    message,
                    "Password changed successfully!",
                    "green"
                );

            } catch (error) {

                setMessage(
                    message,
                    error.message,
                    "red"
                );

            } finally {

                if (submitButton) submitButton.disabled = false;

            }

        }
    );

}


/* =========================================
   11. STUDENT LOGOUT
========================================= */

const studentLogoutButton =
    document.getElementById("studentLogoutButton");

if (studentLogoutButton) {

    studentLogoutButton.addEventListener(
        "click",
        async function () {

            try {

                studentLogoutButton.disabled = true;

                const response = await fetch(
                    `${STUDENT_API}/logout`,
                    {
                        method: "POST",
                        credentials: "include"
                    }
                );

                const data = await readResponse(response);

                if (!response.ok) {
                    throw new Error(
                        data.message || "Logout failed. Please try again."
                    );
                }

                if (studentDashboardSection) {
                    studentDashboardSection.hidden = true;
                }

                if (studentPasswordSection) {
                    studentPasswordSection.hidden = true;
                }

                if (studentLoginSection) {
                    studentLoginSection.hidden = false;
                }

                if (studentLoginForm) {
                    studentLoginForm.reset();
                }

                if (studentChangePasswordForm) {
                    studentChangePasswordForm.reset();
                }

                if (studentDashboardPasswordForm) {
                    studentDashboardPasswordForm.hidden = true;
                    studentDashboardPasswordForm.reset();
                }

                setMessage(
                    studentLoginMessage,
                    "You have logged out successfully.",
                    "green"
                );

            } catch (error) {

                alert(error.message);

            } finally {

                studentLogoutButton.disabled = false;

            }

        }
    );

}


/* =========================================
   12. ADMIN LOGIN DEMO
========================================= */

// Real Admin Login is available through admin.html.
// This section on index.html remains a demo interface.

const adminLoginForm =
    document.getElementById("adminLoginForm");

const adminLoginMessage =
    document.getElementById("adminLoginMessage");

if (adminLoginForm) {

    adminLoginForm.addEventListener(
        "submit",
        function (event) {

            event.preventDefault();

            setMessage(
                adminLoginMessage,
                "Please use the Admin Dashboard to login.",
                "#153761"
            );

            adminLoginForm.reset();

        }
    );

}


/* =========================================
   13. SMOOTH SCROLL
========================================= */

const internalLinks =
    document.querySelectorAll('a[href^="#"]');

internalLinks.forEach(function (link) {

    link.addEventListener("click", function (event) {

        const targetId =
            link.getAttribute("href");

        if (!targetId || targetId === "#") {
            return;
        }

        const targetSection =
            document.querySelector(targetId);

        if (targetSection) {

            event.preventDefault();

            targetSection.scrollIntoView({
                behavior: "smooth",
                block: "start"
            });

        }

    });

});


/* =========================================
   JAVASCRIPT LOADED SUCCESSFULLY
========================================= */

console.log(
    "D.S.GROUP EDUCATION - Final JavaScript loaded successfully!"
);

