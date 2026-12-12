Hibernate mapping fix
=====================

Updated:
student_management-abdul/demo/src/main/java/com/example/demo/model/auth/AppUser.java

Added the missing @ManyToOne annotation to the Department field and imported
jakarta.persistence.ManyToOne. The department_id column is now mapped as a
many-to-one association.

Student.java and Department.java were left unchanged.

Open the demo folder as a Maven project in IntelliJ IDEA, ensure your local
Java/Maven and database configuration are available, then reload Maven and
run DemoApplication.

Note: A Maven compile could not be completed in this environment because the
Maven wrapper could not download Maven from Maven Central. The source change
was applied to the uploaded project; please run a build in your environment.
