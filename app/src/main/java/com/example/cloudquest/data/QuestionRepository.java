package com.example.cloudquest.data;

import com.example.cloudquest.model.Question;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides the predefined CloudQuest question bank.
 *
 * Contains 30 questions distributed across the
 * Foundational, Associate and Professional tiers.
 *
 * Supports question retrieval by tier and question ID.
 */
public class QuestionRepository {

    private final List<Question> questions;

    /**
     * Initialises the complete question bank.
     */
    public QuestionRepository() {

        questions = new ArrayList<>();

        loadFoundationalQuestions();
        loadAssociateQuestions();
        loadProfessionalQuestions();
    }

    // ==========================================
    // FOUNDATIONAL TIER
    // ==========================================

    /**
     * Loads the ten Foundational questions.
     */
    private void loadFoundationalQuestions() {

        // F001 - Amazon S3
        questions.add(new Question(
                "F001",
                Question.FOUNDATIONAL,
                "A company needs to store images, documents "
                        + "and backup files in the cloud. "
                        + "Which AWS service should it use?",
                Arrays.asList(
                        "Amazon EC2",
                        "Amazon S3",
                        "Amazon VPC",
                        "AWS IAM"
                ),
                1,
                "Amazon S3 provides scalable object storage "
                        + "for files, images, documents and backups."
        ));

        // F002 - Amazon EC2
        questions.add(new Question(
                "F002",
                Question.FOUNDATIONAL,
                "A developer needs a virtual server to host "
                        + "a web application. Which AWS service "
                        + "provides this functionality?",
                Arrays.asList(
                        "Amazon EC2",
                        "Amazon S3",
                        "Amazon Route 53",
                        "Amazon CloudFront"
                ),
                0,
                "Amazon EC2 provides configurable virtual "
                        + "servers for running applications."
        ));

        // F003 - AWS IAM
        questions.add(new Question(
                "F003",
                Question.FOUNDATIONAL,
                "An administrator needs to manage user "
                        + "permissions and access to AWS resources. "
                        + "Which service should be used?",
                Arrays.asList(
                        "Amazon CloudFront",
                        "Amazon RDS",
                        "AWS IAM",
                        "Amazon S3"
                ),
                2,
                "AWS Identity and Access Management (IAM) "
                        + "controls access to AWS services "
                        + "and resources."
        ));

        // F004 - Amazon VPC
        questions.add(new Question(
                "F004",
                Question.FOUNDATIONAL,
                "A company wants to launch AWS resources "
                        + "inside a logically isolated virtual network. "
                        + "Which service meets this requirement?",
                Arrays.asList(
                        "AWS Lambda",
                        "Amazon RDS",
                        "Amazon S3",
                        "Amazon VPC"
                ),
                3,
                "Amazon Virtual Private Cloud (VPC) allows "
                        + "organisations to create isolated "
                        + "virtual networks."
        ));

        // F005 - Cloud computing benefits
        questions.add(new Question(
                "F005",
                Question.FOUNDATIONAL,
                "A startup wants to avoid purchasing expensive "
                        + "physical servers before launching its "
                        + "application. Which cloud computing benefit "
                        + "addresses this requirement?",
                Arrays.asList(
                        "Fixed infrastructure capacity",
                        "Pay-as-you-go pricing",
                        "Manual hardware maintenance",
                        "Permanent hardware ownership"
                ),
                1,
                "Pay-as-you-go pricing allows organisations "
                        + "to pay for resources they consume "
                        + "instead of purchasing infrastructure upfront."
        ));

        // F006 - Availability Zones
        questions.add(new Question(
                "F006",
                Question.FOUNDATIONAL,
                "A company wants its application to remain "
                        + "available if one data centre location fails. "
                        + "Which AWS design should it use?",
                Arrays.asList(
                        "Deploy across multiple Availability Zones",
                        "Use one EC2 instance only",
                        "Use one Availability Zone",
                        "Disable automated backups"
                ),
                0,
                "Deploying resources across multiple "
                        + "Availability Zones improves availability "
                        + "and resilience against location failures."
        ));

        // F007 - AWS Lambda
        questions.add(new Question(
                "F007",
                Question.FOUNDATIONAL,
                "A developer wants to execute application code "
                        + "without managing virtual servers. "
                        + "Which AWS service is most appropriate?",
                Arrays.asList(
                        "Amazon VPC",
                        "Amazon EC2",
                        "AWS Lambda",
                        "Amazon Route 53"
                ),
                2,
                "AWS Lambda executes code in response to events "
                        + "without requiring developers to manage servers."
        ));

        // F008 - Shared Responsibility Model
        questions.add(new Question(
                "F008",
                Question.FOUNDATIONAL,
                "Under the AWS Shared Responsibility Model, "
                        + "who is responsible for protecting the "
                        + "physical infrastructure of AWS data centres?",
                Arrays.asList(
                        "The application developer",
                        "The customer",
                        "The internet service provider",
                        "AWS"
                ),
                3,
                "AWS is responsible for security of the cloud, "
                        + "including its physical infrastructure. "
                        + "Customers are responsible for security "
                        + "in the cloud according to the services used."
        ));

        // F009 - Matching AWS services
        Map<String, String> f009 = new LinkedHashMap<>();

        f009.put("Amazon S3", "Object storage");
        f009.put("Amazon EC2", "Virtual servers");
        f009.put("Amazon VPC", "Virtual networking");
        f009.put("AWS IAM", "Access management");

        questions.add(new Question(
                "F009",
                Question.FOUNDATIONAL,
                "Match each AWS service with its primary function.",
                f009,
                "Amazon S3 provides object storage, EC2 provides "
                        + "virtual servers, VPC provides virtual networking "
                        + "and IAM manages access permissions."
        ));

        // F010 - Matching cloud concepts
        Map<String, String> f010 = new LinkedHashMap<>();

        f010.put("Scalability", "Ability to handle increased demand");
        f010.put("Elasticity", "Adjusting resources to changing demand");
        f010.put("High availability", "Minimising service downtime");
        f010.put("Fault tolerance", "Continuing operation despite failures");

        questions.add(new Question(
                "F010",
                Question.FOUNDATIONAL,
                "Match each cloud computing concept "
                        + "with its correct definition.",
                f010,
                "Scalability handles growth, elasticity adjusts "
                        + "resources to demand, high availability "
                        + "minimises downtime and fault tolerance "
                        + "supports continued operation during failures."
        ));
    }

    // ==========================================
    // ASSOCIATE TIER
    // ==========================================

    /**
     * Loads the ten Associate questions.
     */
    private void loadAssociateQuestions() {

        // A001 - EC2 Auto Scaling
        questions.add(new Question(
                "A001",
                Question.ASSOCIATE,
                "An online store experiences unpredictable "
                        + "traffic increases. Which AWS feature "
                        + "automatically adjusts the number "
                        + "of EC2 instances?",
                Arrays.asList(
                        "Amazon Route 53",
                        "Amazon S3 Versioning",
                        "Amazon EC2 Auto Scaling",
                        "AWS IAM"
                ),
                2,
                "Amazon EC2 Auto Scaling adjusts the number "
                        + "of instances according to configured "
                        + "scaling policies and demand."
        ));

        // A002 - Application Load Balancer
        questions.add(new Question(
                "A002",
                Question.ASSOCIATE,
                "A web application runs on several EC2 instances. "
                        + "Which service distributes HTTP and HTTPS "
                        + "requests across healthy instances?",
                Arrays.asList(
                        "Application Load Balancer",
                        "Amazon S3",
                        "AWS IAM",
                        "Amazon EBS"
                ),
                0,
                "An Application Load Balancer distributes "
                        + "application-layer traffic across healthy "
                        + "registered targets."
        ));

        // A003 - Amazon RDS Multi-AZ
        questions.add(new Question(
                "A003",
                Question.ASSOCIATE,
                "A company requires a managed relational database "
                        + "with automatic failover to a standby instance. "
                        + "Which configuration should it use?",
                Arrays.asList(
                        "Amazon S3 Standard",
                        "Amazon RDS Single-AZ",
                        "Amazon EC2 with one database instance",
                        "Amazon RDS Multi-AZ deployment"
                ),
                3,
                "An Amazon RDS Multi-AZ DB instance deployment "
                        + "maintains a standby instance in another "
                        + "Availability Zone and supports automatic failover."
        ));

        // A004 - Amazon CloudFront
        questions.add(new Question(
                "A004",
                Question.ASSOCIATE,
                "A website has visitors around the world. "
                        + "Which AWS service can cache content "
                        + "closer to users to reduce latency?",
                Arrays.asList(
                        "Amazon RDS",
                        "Amazon CloudFront",
                        "Amazon VPC",
                        "AWS CloudTrail"
                ),
                1,
                "Amazon CloudFront is a content delivery network "
                        + "that distributes content through globally "
                        + "distributed edge locations."
        ));

        // A005 - NAT Gateway
        questions.add(new Question(
                "A005",
                Question.ASSOCIATE,
                "EC2 instances in a private subnet require "
                        + "outbound IPv4 internet access for updates "
                        + "without accepting unsolicited inbound "
                        + "internet connections. What should be used?",
                Arrays.asList(
                        "A public NAT Gateway",
                        "An Application Load Balancer",
                        "Amazon Route 53",
                        "AWS IAM"
                ),
                0,
                "A public NAT Gateway in a public subnet allows "
                        + "private-subnet resources to initiate outbound "
                        + "internet connections through appropriate routing."
        ));

        // A006 - Security groups
        questions.add(new Question(
                "A006",
                Question.ASSOCIATE,
                "An administrator wants to control inbound "
                        + "and outbound network traffic at the "
                        + "EC2 instance level using stateful rules. "
                        + "Which feature should be used?",
                Arrays.asList(
                        "Network ACL",
                        "Route table",
                        "Security group",
                        "Internet Gateway"
                ),
                2,
                "Security groups act as stateful virtual "
                        + "firewalls for associated resources, "
                        + "including EC2 network interfaces."
        ));

        // A007 - IAM roles
        questions.add(new Question(
                "A007",
                Question.ASSOCIATE,
                "An EC2 application needs to access Amazon S3 "
                        + "without storing permanent AWS access keys. "
                        + "What is the recommended solution?",
                Arrays.asList(
                        "Store access keys in source code",
                        "Use the AWS root account",
                        "Store credentials in a public file",
                        "Attach an IAM role to the EC2 instance"
                ),
                3,
                "An IAM role attached through an instance profile "
                        + "provides temporary credentials and avoids "
                        + "embedding permanent access keys in code."
        ));

        // A008 - Amazon CloudWatch
        questions.add(new Question(
                "A008",
                Question.ASSOCIATE,
                "A developer needs to monitor EC2 CPU utilisation "
                        + "and receive alerts when a configured "
                        + "threshold is exceeded. Which service "
                        + "should be used?",
                Arrays.asList(
                        "AWS IAM",
                        "Amazon CloudWatch",
                        "Amazon Route 53",
                        "Amazon S3"
                ),
                1,
                "Amazon CloudWatch collects metrics and supports "
                        + "alarms that respond to configured thresholds."
        ));

        // A009 - Matching ports and protocols
        Map<String, String> a009 = new LinkedHashMap<>();

        a009.put("HTTP", "80");
        a009.put("HTTPS", "443");
        a009.put("SSH", "22");
        a009.put("DNS", "53");

        questions.add(new Question(
                "A009",
                Question.ASSOCIATE,
                "Match each network protocol with its "
                        + "standard port number.",
                a009,
                "HTTP commonly uses port 80, HTTPS uses 443, "
                        + "SSH uses 22 and traditional DNS uses 53."
        ));

        // A010 - Matching networking components
        Map<String, String> a010 = new LinkedHashMap<>();

        a010.put("Security group", "Stateful resource firewall");
        a010.put("Network ACL", "Stateless subnet firewall");
        a010.put("Internet Gateway", "VPC internet connectivity");
        a010.put("Route table", "Network traffic routing");

        questions.add(new Question(
                "A010",
                Question.ASSOCIATE,
                "Match each Amazon VPC component "
                        + "with its primary responsibility.",
                a010,
                "Security groups provide stateful filtering, "
                        + "network ACLs provide stateless subnet filtering, "
                        + "Internet Gateways enable internet connectivity "
                        + "and route tables determine traffic destinations."
        ));
    }

    // ==========================================
    // PROFESSIONAL TIER
    // ==========================================

    /**
     * Loads the ten Professional questions.
     */
    private void loadProfessionalQuestions() {

        // P001 - Multi-Region disaster recovery
        questions.add(new Question(
                "P001",
                Question.PROFESSIONAL,
                "A business requires its application to recover "
                        + "from the failure of an entire AWS Region. "
                        + "Which architectural approach is appropriate?",
                Arrays.asList(
                        "Deploy everything in one Availability Zone",
                        "Increase the size of one EC2 instance",
                        "Disable cross-region backups",
                        "Implement a Multi-Region recovery architecture"
                ),
                3,
                "A Multi-Region disaster recovery architecture "
                        + "supports recovery from regional failures "
                        + "when data replication and failover are configured."
        ));

        // P002 - Amazon SQS
        questions.add(new Question(
                "P002",
                Question.PROFESSIONAL,
                "An application receives sudden bursts of orders. "
                        + "The processing service cannot immediately "
                        + "handle every request. Which service can "
                        + "buffer requests and decouple the components?",
                Arrays.asList(
                        "Amazon Route 53",
                        "Amazon SQS",
                        "Amazon CloudFront",
                        "AWS IAM"
                ),
                1,
                "Amazon Simple Queue Service (SQS) provides "
                        + "message queues that buffer requests "
                        + "and decouple application components."
        ));

        // P003 - CloudFront Origin Access Control
        questions.add(new Question(
                "P003",
                Question.PROFESSIONAL,
                "A company delivers static website content "
                        + "through CloudFront using a private S3 bucket "
                        + "as a regular S3 origin. How should direct "
                        + "public access to the bucket be prevented?",
                Arrays.asList(
                        "Use CloudFront Origin Access Control "
                                + "with a restrictive bucket policy",
                        "Make every S3 object public",
                        "Disable S3 access restrictions",
                        "Store AWS access keys in the website"
                ),
                0,
                "Origin Access Control allows CloudFront "
                        + "to authenticate requests to a private "
                        + "S3 origin. A restrictive bucket policy "
                        + "can limit access to the distribution."
        ));

        // P004 - Infrastructure as Code
        questions.add(new Question(
                "P004",
                Question.PROFESSIONAL,
                "An organisation needs repeatable infrastructure "
                        + "deployments across development, testing "
                        + "and production environments. Which approach "
                        + "best satisfies this requirement?",
                Arrays.asList(
                        "Configure every resource manually",
                        "Share administrator credentials",
                        "Use Infrastructure as Code",
                        "Create undocumented infrastructure"
                ),
                2,
                "Infrastructure as Code tools such as AWS "
                        + "CloudFormation and Terraform define "
                        + "infrastructure through reusable, "
                        + "version-controlled configurations."
        ));

        // P005 - Amazon Aurora Global Database
        questions.add(new Question(
                "P005",
                Question.PROFESSIONAL,
                "A global application requires a managed "
                        + "relational database with low-latency "
                        + "regional reads and cross-region replication. "
                        + "Which solution is most appropriate?",
                Arrays.asList(
                        "Amazon EBS attached to one EC2 instance",
                        "Amazon RDS Single-AZ",
                        "Amazon S3 Glacier Deep Archive",
                        "Amazon Aurora Global Database"
                ),
                3,
                "Amazon Aurora Global Database supports "
                        + "cross-region replication and local "
                        + "read access through secondary Regions."
        ));

        // P006 - AWS Organizations
        questions.add(new Question(
                "P006",
                Question.PROFESSIONAL,
                "An enterprise manages multiple AWS accounts "
                        + "and needs to establish central permission "
                        + "guardrails across member accounts. "
                        + "Which solution should it use?",
                Arrays.asList(
                        "Amazon CloudFront distributions",
                        "AWS Organizations with Service Control Policies",
                        "Amazon S3 lifecycle rules",
                        "EC2 security groups"
                ),
                1,
                "AWS Organizations supports central account "
                        + "management. Service Control Policies "
                        + "define maximum available permissions "
                        + "for affected member accounts."
        ));

        // P007 - Amazon S3 lifecycle management
        questions.add(new Question(
                "P007",
                Question.PROFESSIONAL,
                "A company stores large volumes of logs that "
                        + "are frequently accessed initially but "
                        + "rarely accessed after several months. "
                        + "Which approach can reduce storage costs?",
                Arrays.asList(
                        "Configure S3 Lifecycle rules to "
                                + "transition eligible objects",
                        "Keep all logs in S3 Standard indefinitely",
                        "Duplicate all logs across multiple buckets",
                        "Disable storage management"
                ),
                0,
                "S3 Lifecycle rules can transition eligible "
                        + "objects to lower-cost storage classes "
                        + "according to their age and access requirements."
        ));

        // P008 - AWS CloudTrail
        questions.add(new Question(
                "P008",
                Question.PROFESSIONAL,
                "A security team needs to investigate who "
                        + "modified AWS resource configurations "
                        + "and when those API actions occurred. "
                        + "Which service should it use?",
                Arrays.asList(
                        "Amazon CloudFront",
                        "Amazon Route 53",
                        "AWS CloudTrail",
                        "Amazon EBS"
                ),
                2,
                "AWS CloudTrail records supported AWS API "
                        + "activity and account events, providing "
                        + "information for auditing and investigations."
        ));

        // P009 - Matching disaster recovery strategies
        Map<String, String> p009 = new LinkedHashMap<>();

        p009.put(
                "Backup and restore",
                "Restore resources and data after failure"
        );

        p009.put(
                "Pilot light",
                "Maintain essential recovery components"
        );

        p009.put(
                "Warm standby",
                "Maintain a scaled-down running environment"
        );

        p009.put(
                "Multi-site active-active",
                "Serve traffic from multiple active environments"
        );

        questions.add(new Question(
                "P009",
                Question.PROFESSIONAL,
                "Match each disaster recovery strategy "
                        + "with its architectural approach.",
                p009,
                "Backup and restore rebuilds resources after failure. "
                        + "Pilot light maintains essential components. "
                        + "Warm standby maintains a scaled-down environment. "
                        + "Active-active uses multiple operational environments."
        ));

        // P010 - Matching architectural services
        Map<String, String> p010 = new LinkedHashMap<>();

        p010.put(
                "Amazon SQS",
                "Message queuing and application decoupling"
        );

        p010.put(
                "Amazon SNS",
                "Publish-subscribe message delivery"
        );

        p010.put(
                "Amazon EventBridge",
                "Event routing between applications"
        );

        p010.put(
                "AWS Step Functions",
                "Workflow orchestration"
        );

        questions.add(new Question(
                "P010",
                Question.PROFESSIONAL,
                "Match each AWS application integration service "
                        + "with its primary architectural responsibility.",
                p010,
                "Amazon SQS provides message queues, SNS supports "
                        + "publish-subscribe delivery, EventBridge "
                        + "routes events and Step Functions "
                        + "orchestrates workflows."
        ));
    }

    // ==========================================
    // QUESTION RETRIEVAL METHODS
    // ==========================================

    /**
     * Returns all questions belonging to a learning tier.
     *
     * @param tier Selected learning tier
     * @return Questions belonging to the selected tier
     */
    public List<Question> getQuestions(String tier) {

        List<Question> tierQuestions = new ArrayList<>();

        for (Question question : questions) {

            if (question.getTier().equalsIgnoreCase(tier)) {
                tierQuestions.add(question);
            }
        }

        return tierQuestions;
    }

    /**
     * Retrieves an individual question by its unique ID.
     *
     * @param questionId Unique question identifier
     * @return Matching question, or null if not found
     */
    public Question getQuestionById(String questionId) {

        for (Question question : questions) {

            if (question.getQuestionId().equals(questionId)) {
                return question;
            }
        }

        return null;
    }

    /**
     * Retrieves questions using a collection of question IDs.
     *
     * Used for incorrectly answered question revision.
     *
     * @param questionIds IDs of the requested questions
     * @return List of matching question objects
     */
    public List<Question> getQuestionsByIds(
            List<String> questionIds) {

        List<Question> selectedQuestions = new ArrayList<>();

        if (questionIds == null) {
            return selectedQuestions;
        }

        for (String questionId : questionIds) {

            Question question = getQuestionById(questionId);

            // Prevent duplicate questions in revision sessions
            if (question != null
                    && !selectedQuestions.contains(question)) {

                selectedQuestions.add(question);
            }
        }

        return selectedQuestions;
    }

    /**
     * Returns a copy of the complete question bank.
     *
     * @return All available questions
     */
    public List<Question> getAllQuestions() {

        return new ArrayList<>(questions);
    }

    /**
     * Returns the total number of available questions.
     *
     * @return Question bank size
     */
    public int getQuestionCount() {

        return questions.size();
    }
}
